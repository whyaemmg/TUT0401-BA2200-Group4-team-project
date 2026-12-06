package org.example.cocktailcraft.data_access.remote;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.net.http.HttpTimeoutException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.DateTimeException;
import java.time.Duration;
import java.time.Instant;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Flow;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.regex.Pattern;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.Strictness;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationDataAccessInterface;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException.Reason;

public final class WikimediaApiClient implements IngredientInformationDataAccessInterface {
    private static final String API_PATH = "/w/api.php";
    private static final String USER_AGENT =
            "CocktailCraft/0.1 (https://github.com/whyaemmg/TUT0401-BA2200-Group4-team-project)";
    private static final String QUERY = "action=query&format=json&formatversion=2&redirects=1"
            + "&prop=extracts%7Cinfo%7Cpageprops&exintro=1&explaintext=1&exchars=360"
            + "&ppprop=disambiguation&meta=siteinfo&siprop=rightsinfo";
    private static final String ARTICLE_PATH = "/wiki/";
    private static final Pattern LICENSE_PATH =
            Pattern.compile("/licenses/by-sa/4\\.0(?:/|/deed\\.[A-Za-z0-9_-]+)?");
    private static final Duration DEFAULT_COOLDOWN = Duration.ofSeconds(5);
    private static final Map<String, Map<String, String>> TITLES = Map.of(
            "strawberry", Map.of("en", "Strawberry", "fr", "Fraise", "zh", "草莓"),
            "lemon", Map.of("en", "Lemon", "fr", "Citron", "zh", "柠檬"),
            "mint", Map.of("en", "Mentha", "fr", "Menthe", "zh", "薄荷屬"),
            "ginger", Map.of("en", "Ginger", "fr", "Gingembre", "zh", "薑"),
            "cinnamon", Map.of("en", "Cinnamon", "fr", "Cannelle", "zh", "桂皮"),
            "pineapple-juice", Map.of("en", "Pineapple juice", "fr", "Jus d'ananas", "zh", "鳳梨汁"),
            "orange-juice", Map.of("en", "Orange juice", "fr", "Jus d'orange", "zh", "橙汁"),
            "grapefruit-juice", Map.of("en", "Grapefruit juice", "fr", "Jus de pamplemousse", "zh", "葡萄柚汁")
    );

    private final URI loopbackEndpoint;
    private final long requestTimeoutNanos;
    private final Clock clock;
    private final HttpClient httpClient;
    private final Gson gson = new GsonBuilder().setStrictness(Strictness.STRICT).create();

    private Instant retryAt = Instant.MIN;
    private Reason cooldownReason;

    public WikimediaApiClient() {
        this(null, Duration.ofSeconds(3), Duration.ofSeconds(7), Clock.systemUTC());
    }

    public static boolean supportsIngredient(String ingredientId) {
        return ingredientId != null && TITLES.containsKey(ingredientId);
    }

    WikimediaApiClient(URI loopbackEndpoint, Duration connectTimeout, Duration requestTimeout, Clock clock) {
        if (loopbackEndpoint != null) {
            final String host = loopbackEndpoint.getHost();
            if (!("127.0.0.1".equals(host) || "[::1]".equals(host))
                    || !"http".equals(loopbackEndpoint.getScheme()) || !API_PATH.equals(loopbackEndpoint.getRawPath())
                    || loopbackEndpoint.getRawUserInfo() != null || loopbackEndpoint.getRawQuery() != null
                    || loopbackEndpoint.getRawFragment() != null) {
                throw new IllegalArgumentException("Use a loopback HTTP endpoint for Wikimedia tests.");
            }
        }
        if (requestTimeout.isZero() || requestTimeout.isNegative()) {
            throw new IllegalArgumentException("The request deadline must be positive.");
        }
        this.loopbackEndpoint = loopbackEndpoint;
        requestTimeoutNanos = TimeUnit.NANOSECONDS.convert(requestTimeout);
        this.clock = Objects.requireNonNull(clock);
        httpClient = HttpClient.newBuilder()
                .connectTimeout(connectTimeout)
                .followRedirects(HttpClient.Redirect.NEVER)
                .build();
    }

    @Override
    public IngredientArticle getArticle(String ingredientId, String languageCode)
            throws IngredientInformationException {
        final Map<String, String> articles = ingredientId == null ? null : TITLES.get(ingredientId);
        if (articles == null) {
            throw new IngredientInformationException(Reason.UNSUPPORTED_INGREDIENT);
        }
        final String title = languageCode == null ? null : articles.get(languageCode);
        if (title == null) {
            throw new IngredientInformationException(Reason.UNSUPPORTED_LANGUAGE);
        }

        final boolean simplifiedChinese = "zh".equals(languageCode);
        final String wikiHost = languageCode + ".wikipedia.org";
        final URI endpoint = loopbackEndpoint == null ? URI.create("https://" + wikiHost + API_PATH) : loopbackEndpoint;
        final String languageQuery = simplifiedChinese
                ? "&inprop=url%7Cvarianttitles&variant=zh-hans&uselang=zh-hans"
                : "&inprop=url";
        final URI url = URI.create(endpoint + "?" + QUERY + languageQuery
                + "&titles=" + URLEncoder.encode(title, StandardCharsets.UTF_8));
        final HttpRequest request = HttpRequest.newBuilder(url)
                .header("User-Agent", USER_AGENT)
                .header("Accept", "application/json")
                .GET()
                .build();

        final HttpResponse<String> response = send(request);
        final Reason throttleReason = throttleReason(response.statusCode());
        if (throttleReason != null) {
            throw throttleFailure(throttleReason);
        }
        if (response.statusCode() != 200) {
            throw new IngredientInformationException(Reason.HTTP_ERROR);
        }
        return parseArticle(response.body(), wikiHost, simplifiedChinese);
    }

    private IngredientArticle parseArticle(String body, String wikiHost, boolean simplifiedChinese)
            throws IngredientInformationException {
        try {
            final JsonObject root = gson.fromJson(body, JsonObject.class);
            if (root != null && root.has("error")) {
                throw new IngredientInformationException(Reason.API_ERROR);
            }
            final JsonObject query = requireObject(root, "query");
            final JsonElement pagesElement = query.get("pages");
            if (pagesElement == null || !pagesElement.isJsonArray()) {
                throw invalidResponse();
            }
            final JsonArray pages = pagesElement.getAsJsonArray();
            if (pages.size() != 1 || !pages.get(0).isJsonObject()) {
                throw invalidResponse();
            }

            final JsonObject page = pages.get(0).getAsJsonObject();
            if (isMissing(page)) {
                throw new IngredientInformationException(Reason.NOT_FOUND);
            }
            if (page.has("pageprops") && requireObject(page, "pageprops").has("disambiguation")) {
                throw new IngredientInformationException(Reason.AMBIGUOUS_ARTICLE);
            }
            if (requireInteger(page, "ns") != 0 || requireInteger(page, "pageid") <= 0) {
                throw invalidResponse();
            }

            final String extract = getExtract(page);
            final String title = simplifiedChinese
                    ? requireString(requireObject(page, "varianttitles"), "zh-hans")
                    : requireString(page, "title");
            final URI sourceUrl = articleUrl(requireString(page, "canonicalurl"), wikiHost);
            final JsonObject rights = requireObject(query, "rightsinfo");
            return new IngredientArticle(title, extract, sourceUrl, requireString(rights, "text"),
                    licenseUrl(requireString(rights, "url")), requireInteger(page, "lastrevid"));
        } catch (JsonParseException | ArithmeticException | IllegalArgumentException exception) {
            throw invalidResponse();
        }
    }

    private HttpResponse<String> send(HttpRequest request) throws IngredientInformationException {
        if (Thread.currentThread().isInterrupted()) {
            throw new IngredientInformationException(Reason.INTERRUPTED);
        }
        checkCooldown();

        final CompletableFuture<Flow.Subscription> bodySubscription = new CompletableFuture<>();
        final long started = System.nanoTime();
        final CompletableFuture<HttpResponse<String>> response = httpClient.sendAsync(request, headers -> {
            final Reason throttleReason = throttleReason(headers.statusCode());
            if (throttleReason != null) {
                recordCooldown(throttleReason, headers.headers().firstValue("Retry-After").orElse(""));
            }
            final HttpResponse.BodySubscriber<String> subscriber = headers.statusCode() == 200
                    ? HttpResponse.BodySubscribers.ofString(StandardCharsets.UTF_8)
                    : HttpResponse.BodySubscribers.replacing("");
            return new CancellableBody(subscriber, bodySubscription);
        });
        try {
            final long remaining = requestTimeoutNanos - (System.nanoTime() - started);
            return response.get(remaining, TimeUnit.NANOSECONDS);
        } catch (TimeoutException exception) {
            response.cancel(true);
            bodySubscription.thenAccept(Flow.Subscription::cancel);
            throw new IngredientInformationException(Reason.TIMEOUT);
        } catch (InterruptedException exception) {
            response.cancel(true);
            bodySubscription.thenAccept(Flow.Subscription::cancel);
            Thread.currentThread().interrupt();
            throw new IngredientInformationException(Reason.INTERRUPTED);
        } catch (ExecutionException exception) {
            final Reason reason = exception.getCause() instanceof HttpTimeoutException
                    ? Reason.TIMEOUT : Reason.NETWORK_ERROR;
            throw new IngredientInformationException(reason);
        }
    }

    private static Reason throttleReason(int statusCode) {
        if (statusCode == 429) {
            return Reason.RATE_LIMITED;
        }
        if (statusCode == 503) {
            return Reason.SERVICE_UNAVAILABLE;
        }
        return null;
    }

    private synchronized void checkCooldown() throws IngredientInformationException {
        if (clock.instant().isBefore(retryAt)) {
            throw new IngredientInformationException(cooldownReason, retryAt);
        }
    }

    private synchronized void recordCooldown(Reason reason, String header) {
        final Instant now = clock.instant();
        final Instant deadline = parseRetryAt(header.strip(), now);
        if (deadline.isAfter(retryAt)) {
            retryAt = deadline;
            cooldownReason = reason;
        }
    }

    private synchronized IngredientInformationException throttleFailure(Reason reason) {
        return new IngredientInformationException(reason, retryAt);
    }

    private static Instant parseRetryAt(String header, Instant now) {
        try {
            if (header.matches("[0-9]+")) {
                return now.plusSeconds(Long.parseLong(header));
            }
            final Instant date = ZonedDateTime.parse(header, DateTimeFormatter.RFC_1123_DATE_TIME).toInstant();
            return date.isBefore(now) ? now : date;
        } catch (DateTimeException | NumberFormatException | ArithmeticException exception) {
            return now.plus(DEFAULT_COOLDOWN);
        }
    }

    private static boolean isMissing(JsonObject page) throws IngredientInformationException {
        final JsonElement missing = page.get("missing");
        if (missing == null) {
            return false;
        }
        if (!missing.isJsonPrimitive() || !missing.getAsJsonPrimitive().isBoolean()) {
            throw invalidResponse();
        }
        return missing.getAsBoolean();
    }

    private static String getExtract(JsonObject page) throws IngredientInformationException {
        final JsonElement extract = page.get("extract");
        if (extract == null || (isString(extract) && extract.getAsString().isBlank())) {
            throw new IngredientInformationException(Reason.EMPTY_EXTRACT);
        }
        return requireString(page, "extract");
    }

    private static JsonObject requireObject(JsonObject parent, String key) throws IngredientInformationException {
        final JsonElement value = parent == null ? null : parent.get(key);
        if (value == null || !value.isJsonObject()) {
            throw invalidResponse();
        }
        return value.getAsJsonObject();
    }

    private static String requireString(JsonObject parent, String key) throws IngredientInformationException {
        final JsonElement value = parent.get(key);
        if (!isString(value) || value.getAsString().isBlank()) {
            throw invalidResponse();
        }
        return value.getAsString();
    }

    private static boolean isString(JsonElement value) {
        return value != null && value.isJsonPrimitive() && value.getAsJsonPrimitive().isString();
    }

    private static long requireInteger(JsonObject parent, String key) throws IngredientInformationException {
        final JsonElement value = parent.get(key);
        if (value == null || !value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw invalidResponse();
        }
        return value.getAsBigDecimal().longValueExact();
    }

    private static URI articleUrl(String value, String wikiHost) throws IngredientInformationException {
        final URI uri = requireHttpsUrl(value, wikiHost);
        final String path = uri.getPath();
        if (!path.startsWith(ARTICLE_PATH)) {
            throw invalidResponse();
        }
        final String title = path.substring(ARTICLE_PATH.length());
        if (title.isBlank() || title.contains("/") || ".".equals(title) || "..".equals(title)
                || title.chars().anyMatch(Character::isISOControl)) {
            throw invalidResponse();
        }
        return uri;
    }

    private static URI licenseUrl(String value) throws IngredientInformationException {
        final URI uri = requireHttpsUrl(value, "creativecommons.org");
        if (!LICENSE_PATH.matcher(uri.getRawPath()).matches()) {
            throw invalidResponse();
        }
        return uri;
    }

    private static URI requireHttpsUrl(String value, String host) throws IngredientInformationException {
        final URI uri = URI.create(value);
        if (!"https".equalsIgnoreCase(uri.getScheme()) || !host.equalsIgnoreCase(uri.getHost())
                || uri.getPort() != -1 || uri.getRawUserInfo() != null
                || uri.getRawQuery() != null || uri.getRawFragment() != null) {
            throw invalidResponse();
        }
        return uri;
    }

    private static IngredientInformationException invalidResponse() {
        return new IngredientInformationException(Reason.INVALID_RESPONSE);
    }

    private static final class CancellableBody implements HttpResponse.BodySubscriber<String> {
        private final HttpResponse.BodySubscriber<String> delegate;
        private final CompletableFuture<Flow.Subscription> subscription;

        private CancellableBody(HttpResponse.BodySubscriber<String> delegate,
                                CompletableFuture<Flow.Subscription> subscription) {
            this.delegate = delegate;
            this.subscription = subscription;
        }

        @Override
        public CompletionStage<String> getBody() {
            return delegate.getBody();
        }

        @Override
        public void onSubscribe(Flow.Subscription bodySubscription) {
            delegate.onSubscribe(bodySubscription);
            subscription.complete(bodySubscription);
        }

        @Override
        public void onNext(List<ByteBuffer> buffers) {
            delegate.onNext(buffers);
        }

        @Override
        public void onError(Throwable failure) {
            delegate.onError(failure);
        }

        @Override
        public void onComplete() {
            delegate.onComplete();
        }
    }
}
