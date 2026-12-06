package org.example.cocktailcraft.data_access.remote;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.FutureTask;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException.Reason;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WikimediaApiClientTest {
    private static final String EXTRACT = "A short, plain-text introduction about a food ingredient.";
    private static final String LICENSE = "Creative Commons Attribution-Share Alike 4.0";
    private static final String LICENSE_URL = "https://creativecommons.org/licenses/by-sa/4.0/";
    private static final Instant NOW = Instant.parse("2026-12-06T12:00:00Z");
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(3);
    private static final Duration RESPONSE_TIMEOUT = Duration.ofSeconds(7);
    private static final Duration SHORT_DEADLINE = Duration.ofSeconds(1);
    private static final Duration TEST_BOUND = Duration.ofSeconds(5);

    private final BlockingQueue<Request> requests = new LinkedBlockingQueue<>();
    private final MutableClock clock = new MutableClock();
    private HttpServer server;
    private URI endpoint;
    private WikimediaApiClient client;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        endpoint = URI.create("http://127.0.0.1:" + server.getAddress().getPort() + "/w/api.php");
        client = client(RESPONSE_TIMEOUT);
        server.start();
    }

    @AfterEach
    void stopServer() {
        if (server != null) {
            server.stop(0);
        }
    }

    @ParameterizedTest
    @CsvSource({
        "strawberry, en, Strawberry, Strawberry",
        "strawberry, fr, Fraise, Fraise",
        "strawberry, zh, 草莓, 草莓",
        "lemon, en, Lemon, Lemon",
        "lemon, fr, Citron, Citron",
        "lemon, zh, 柠檬, 柠檬",
        "mint, en, Mentha, Mentha",
        "mint, fr, Menthe, Menthe",
        "mint, zh, 薄荷屬, 薄荷属",
        "ginger, en, Ginger, Ginger",
        "ginger, fr, Gingembre, Gingembre",
        "ginger, zh, 薑, 姜",
        "cinnamon, en, Cinnamon, Cinnamon",
        "cinnamon, fr, Cannelle, Cannelle",
        "cinnamon, zh, 桂皮, 桂皮",
        "pineapple-juice, en, Pineapple juice, Pineapple juice",
        "pineapple-juice, fr, Jus d'ananas, Jus d'ananas",
        "pineapple-juice, zh, 鳳梨汁, 凤梨汁",
        "orange-juice, en, Orange juice, Orange juice",
        "orange-juice, fr, Jus d'orange, Jus d'orange",
        "orange-juice, zh, 橙汁, 橙汁",
        "grapefruit-juice, en, Grapefruit juice, Grapefruit juice",
        "grapefruit-juice, fr, Jus de pamplemousse, Jus de pamplemousse",
        "grapefruit-juice, zh, 葡萄柚汁, 葡萄柚汁"
    })
    void requestsTheMappedTitleAndParsesAnAttributedArticle(String id, String language, String title,
                                                             String displayTitle)
            throws IngredientInformationException {
        final String source = "https://" + language + ".wikipedia.org/wiki/"
                + URLEncoder.encode(title, StandardCharsets.UTF_8);
        final JsonObject response = response(title, source);
        final boolean simplifiedChinese = "zh".equals(language);
        if (simplifiedChinese) {
            final JsonObject variants = new JsonObject();
            variants.addProperty("zh-hans", displayTitle);
            page(response).add("varianttitles", variants);
            rights(response).addProperty("url", LICENSE_URL + "deed.zh");
        }
        respond(200, response.toString());

        assertTrue(WikimediaApiClient.supportsIngredient(id));
        final IngredientArticle article = client.getArticle(id, language);

        assertEquals(displayTitle, article.getTitle());
        assertEquals(EXTRACT, article.getExcerpt());
        assertEquals(URI.create(source), article.getSourceUrl());
        assertEquals(LICENSE, article.getLicenseName());
        assertEquals(URI.create(simplifiedChinese ? LICENSE_URL + "deed.zh" : LICENSE_URL),
                article.getLicenseUrl());
        assertEquals(42, article.getRevisionId());

        final Request request = requests.poll();
        assertNotNull(request);
        assertEquals("GET", request.method);
        assertEquals("/w/api.php", request.uri.getPath());
        assertEquals("application/json", request.accept);
        assertEquals("CocktailCraft/0.1 (https://github.com/whyaemmg/TUT0401-BA2200-Group4-team-project)",
                request.userAgent);
        assertNull(request.authorization);
        assertNull(request.cookie);
        assertEquals(0, request.bodyLength);
        assertEquals(expectedQuery(title, simplifiedChinese), decodedQuery(request.uri));
        if ("薄荷屬".equals(title)) {
            assertTrue(request.uri.getRawQuery().endsWith("titles=%E8%96%84%E8%8D%B7%E5%B1%AC"));
        }
        assertTrue(requests.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
        "lime-juice", "lemon-juice", "cinnamon-syrup", "Strawberry", " lime ", "mint&username=sample"
    })
    void rejectsUnsupportedIngredientIdsWithoutSendingRequests(String id) {
        respond(200, mintResponse().toString());

        assertFalse(WikimediaApiClient.supportsIngredient(id));
        assertFailure(Reason.UNSUPPORTED_INGREDIENT, client, id, "en");
        assertTrue(requests.isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"es", "zh-hant", "en.wikipedia.org"})
    void rejectsUnsupportedLanguageCodesWithoutSendingRequests(String language) {
        respond(200, mintResponse().toString());

        assertFailure(Reason.UNSUPPORTED_LANGUAGE, client, "mint", language);
        assertTrue(requests.isEmpty());
    }

    @Test
    void detectsMissingArticleEvenWithACanonicalUrl() {
        final JsonObject missing = mintResponse();
        page(missing).addProperty("missing", true);
        page(missing).remove("pageid");
        respond(200, missing.toString());

        assertFailure(Reason.NOT_FOUND, client, "mint", "en");
    }

    @Test
    void detectsEmptyDisambiguationMarkerEvenWhenThereIsAnExtract() {
        final JsonObject ambiguous = mintResponse();
        final JsonObject properties = new JsonObject();
        properties.addProperty("disambiguation", "");
        page(ambiguous).add("pageprops", properties);
        respond(200, ambiguous.toString());

        assertFailure(Reason.AMBIGUOUS_ARTICLE, client, "mint", "en");
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void reportsBlankOrOmittedExtract(boolean blank) {
        final JsonObject empty = mintResponse();
        page(empty).remove("extract");
        if (blank) {
            page(empty).addProperty("extract", "   ");
        }
        respond(200, empty.toString());

        assertFailure(Reason.EMPTY_EXTRACT, client, "mint", "en");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "", "{bad}", "[]", "null", "{}", "{\"query\":{\"pages\":[null]}}", "{\"query\":{\"pages\":[]}}"
    })
    void rejectsInvalidJsonOrPageEnvelope(String body) {
        respond(200, body);

        assertFailure(Reason.INVALID_RESPONSE, client, "mint", "en");
    }

    @Test
    void rejectsAMissingFlagOfTheWrongType() {
        final JsonObject response = mintResponse();
        page(response).addProperty("missing", "true");
        respond(200, response.toString());

        assertFailure(Reason.INVALID_RESPONSE, client, "mint", "en");
    }

    @Test
    void distinguishesAnApiErrorFromAnHttpErrorWithoutExposingTheBody() {
        respond(200, "{\"error\":{\"code\":\"badvalue\",\"info\":\"synthetic diagnostic\"}}");

        final IngredientInformationException failure = assertFailure(Reason.API_ERROR, client, "mint", "en");
        assertFalse(failure.getMessage().contains("synthetic diagnostic"));
        assertEquals(1, requests.size());
    }

    @ParameterizedTest
    @ValueSource(ints = {204, 404, 500})
    void reportsOtherHttpFailuresWithoutRetrying(int status) {
        respond(status, "");

        assertFailure(Reason.HTTP_ERROR, client, "mint", "en");
        assertEquals(1, requests.size());
    }

    @Test
    void doesNotFollowHttpRedirects() {
        handle(exchange -> {
            exchange.getResponseHeaders().set("Location", "/different");
            reply(exchange, 302, "");
        });
        server.createContext("/different", exchange -> {
            requests.add(new Request(exchange));
            exchange.close();
        });

        assertFailure(Reason.HTTP_ERROR, client, "mint", "en");
        assertEquals(1, requests.size());
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "http://en.wikipedia.org/wiki/Mentha", "https://fr.wikipedia.org/wiki/Mentha",
        "https://en.wikipedia.org.example.invalid/wiki/Mentha", "https://user@en.wikipedia.org/wiki/Mentha",
        "https://en.wikipedia.org/wiki/..", "https://en.wikipedia.org/wiki/%2e%2e",
        "https://en.wikipedia.org/wiki/%2F..", "https://en.wikipedia.org/wiki/Mentha?redirect=1",
        "https://en.wikipedia.org/w/index.php", "https://en.wikipedia.org/wiki/Mentha#lead"
    })
    void rejectsUnsafeOrNoncanonicalArticleUrls(String url) {
        respond(200, response("Mentha", url).toString());

        assertFailure(Reason.INVALID_RESPONSE, client, "mint", "en");
    }

    @ParameterizedTest
    @ValueSource(strings = {
        "http://creativecommons.org/licenses/by-sa/4.0/",
        "https://other.example/licenses/by-sa/4.0/",
        "https://creativecommons.org/licenses/by-sa/4.0fake",
        "https://creativecommons.org/licenses/by-sa/4.0deed.zh",
        "https://creativecommons.org/licenses/by-sa/4.0/?target=other",
        "https://creativecommons.org/licenses/by-nc/4.0/"
    })
    void rejectsUnsafeOrUnsupportedLicenseUrls(String url) {
        final JsonObject response = mintResponse();
        rights(response).addProperty("url", url);
        respond(200, response.toString());

        assertFailure(Reason.INVALID_RESPONSE, client, "mint", "en");
    }

    @Test
    void requiresLicenseMetadataForAnExcerpt() {
        final JsonObject response = mintResponse();
        response.getAsJsonObject("query").remove("rightsinfo");
        respond(200, response.toString());

        assertFailure(Reason.INVALID_RESPONSE, client, "mint", "en");
    }

    @Test
    void requiresTheRequestedChineseDisplayVariant() {
        respond(200, response("薄荷屬", "https://zh.wikipedia.org/wiki/%E8%96%84%E8%8D%B7%E5%B1%AC").toString());

        assertFailure(Reason.INVALID_RESPONSE, client, "mint", "zh");
    }

    @ParameterizedTest
    @CsvSource({
        "429, RATE_LIMITED, 12, 12",
        "503, SERVICE_UNAVAILABLE, 'Sun, 6 Dec 2026 12:00:19 GMT', 19",
        "429, RATE_LIMITED, invalid-delay, 5",
        "503, SERVICE_UNAVAILABLE, , 5",
        "429, RATE_LIMITED, -10, 5",
        "503, SERVICE_UNAVAILABLE, 9223372036854775807, 5"
    })
    void enforcesRetryAfterOrFiveSecondDefault(int status, Reason reason, String header, long waitSeconds)
            throws IngredientInformationException {
        handle(exchange -> {
            if (requests.size() == 1) {
                if (header != null) {
                    exchange.getResponseHeaders().set("Retry-After", header);
                }
                reply(exchange, status, "");
            } else {
                reply(exchange, 200, response("Citron", "https://fr.wikipedia.org/wiki/Citron").toString());
            }
        });
        final Instant retryAt = NOW.plusSeconds(waitSeconds);

        assertEquals(Optional.of(retryAt), assertFailure(reason, client, "mint", "en").getRetryAt());
        assertEquals(1, requests.size());

        clock.setInstant(retryAt.minusNanos(1));
        assertEquals(Optional.of(retryAt), assertFailure(reason, client, "lemon", "fr").getRetryAt());
        assertEquals(1, requests.size());

        clock.setInstant(retryAt);
        assertEquals("Citron", client.getArticle("lemon", "fr").getTitle());
        assertEquals(2, requests.size());
    }

    @Test
    void recordsCooldownEvenWhenTheErrorBodyStalls() {
        final CountDownLatch bodyStarted = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        handle(exchange -> {
            exchange.getResponseHeaders().set("Retry-After", "10");
            stall(exchange, 503, bodyStarted, release);
        });
        final WikimediaApiClient shortClient = client(SHORT_DEADLINE);

        try {
            assertTimeoutPreemptively(TEST_BOUND, () -> assertFailure(Reason.TIMEOUT, shortClient, "mint", "en"));
            assertEquals(0, bodyStarted.getCount());
            assertEquals(Optional.of(NOW.plusSeconds(10)),
                    assertFailure(Reason.SERVICE_UNAVAILABLE, shortClient, "mint", "en").getRetryAt());
            assertEquals(1, requests.size());
        } finally {
            release.countDown();
        }
    }

    @Test
    void reportsConnectionFailure() {
        stopServer();
        server = null;

        assertFailure(Reason.NETWORK_ERROR, client, "mint", "en");
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 200})
    void appliesTotalDeadlineToDelayedHeadersAndStalledBody(int status) {
        final CountDownLatch requestStarted = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        handle(exchange -> stall(exchange, status, requestStarted, release));

        try {
            assertTimeoutPreemptively(TEST_BOUND,
                    () -> assertFailure(Reason.TIMEOUT, client(SHORT_DEADLINE), "mint", "en"));
            assertEquals(0, requestStarted.getCount(), "The server must reach the intended stall.");
            assertEquals(1, requests.size());
        } finally {
            release.countDown();
        }
    }

    @Test
    void reportsInterruptionAndPreservesTheFlagWhileWaitingForABody() throws Exception {
        final CountDownLatch bodyStarted = new CountDownLatch(1);
        final CountDownLatch release = new CountDownLatch(1);
        handle(exchange -> stall(exchange, 200, bodyStarted, release));
        final FutureTask<Boolean> lookup = new FutureTask<>(() -> {
            assertFailure(Reason.INTERRUPTED, client, "mint", "en");
            return Thread.currentThread().isInterrupted();
        });
        final Thread worker = new Thread(lookup, "wikimedia-test-lookup");
        worker.start();
        try {
            assertTrue(bodyStarted.await(4, TimeUnit.SECONDS));
            assertFalse(lookup.isDone());
            worker.interrupt();
            assertTrue(lookup.get(4, TimeUnit.SECONDS));
            assertEquals(1, requests.size());
        } finally {
            worker.interrupt();
            release.countDown();
        }
    }

    @Test
    void rejectsANonLoopbackOverride() {
        assertThrows(IllegalArgumentException.class,
                () -> new WikimediaApiClient(URI.create("http://example.invalid/w/api.php"),
                        CONNECT_TIMEOUT, RESPONSE_TIMEOUT, clock));
    }

    private WikimediaApiClient client(Duration timeout) {
        return new WikimediaApiClient(endpoint, CONNECT_TIMEOUT, timeout, clock);
    }

    private void respond(int status, String body) {
        handle(exchange -> reply(exchange, status, body));
    }

    private void handle(HttpHandler handler) {
        server.createContext("/w/api.php", exchange -> {
            try {
                requests.add(new Request(exchange));
                handler.handle(exchange);
            } finally {
                exchange.close();
            }
        });
    }

    private static void reply(HttpExchange exchange, int status, String body) throws IOException {
        final byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json");
        exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
        if (bytes.length > 0) {
            exchange.getResponseBody().write(bytes);
        }
    }

    private static void stall(HttpExchange exchange, int status, CountDownLatch ready, CountDownLatch release)
            throws IOException {
        if (status != 0) {
            exchange.sendResponseHeaders(status, 100);
            exchange.getResponseBody().write('{');
            exchange.getResponseBody().flush();
        }
        ready.countDown();
        try {
            release.await(10, TimeUnit.SECONDS);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
        }
    }

    private static IngredientInformationException assertFailure(Reason expected, WikimediaApiClient api, String id,
                                                                String language) {
        final IngredientInformationException exception =
                assertThrows(IngredientInformationException.class, () -> api.getArticle(id, language));
        assertEquals(expected, exception.getReason());
        return exception;
    }

    private static JsonObject response(String title, String source) {
        final JsonObject page = new JsonObject();
        page.addProperty("title", title);
        page.addProperty("ns", 0);
        page.addProperty("pageid", 37);
        page.addProperty("lastrevid", 42);
        page.addProperty("canonicalurl", source);
        page.addProperty("extract", EXTRACT);
        final JsonArray pages = new JsonArray();
        pages.add(page);
        final JsonObject rights = new JsonObject();
        rights.addProperty("text", LICENSE);
        rights.addProperty("url", LICENSE_URL);
        final JsonObject query = new JsonObject();
        query.add("pages", pages);
        query.add("rightsinfo", rights);
        final JsonObject response = new JsonObject();
        response.add("query", query);
        return response;
    }

    private static JsonObject mintResponse() {
        return response("Mentha", "https://en.wikipedia.org/wiki/Mentha");
    }

    private static JsonObject page(JsonObject response) {
        return response.getAsJsonObject("query").getAsJsonArray("pages").get(0).getAsJsonObject();
    }

    private static JsonObject rights(JsonObject response) {
        return response.getAsJsonObject("query").getAsJsonObject("rightsinfo");
    }

    private static Map<String, String> decodedQuery(URI uri) {
        final Map<String, String> decoded = new HashMap<>();
        for (String part : uri.getRawQuery().split("&")) {
            final String[] pair = part.split("=", 2);
            final String key = URLDecoder.decode(pair[0], StandardCharsets.UTF_8);
            assertNull(decoded.put(key, URLDecoder.decode(pair[1], StandardCharsets.UTF_8)));
        }
        return decoded;
    }

    private static Map<String, String> expectedQuery(String title, boolean simplifiedChinese) {
        final Map<String, String> expected = new HashMap<>(Map.of(
                "action", "query", "format", "json", "formatversion", "2", "redirects", "1",
                "prop", "extracts|info|pageprops", "exintro", "1", "explaintext", "1", "exchars", "360",
                "ppprop", "disambiguation", "meta", "siteinfo"
        ));
        expected.put("siprop", "rightsinfo");
        expected.put("titles", title);
        if (simplifiedChinese) {
            expected.put("inprop", "url|varianttitles");
            expected.put("variant", "zh-hans");
            expected.put("uselang", "zh-hans");
        } else {
            expected.put("inprop", "url");
        }
        return expected;
    }

    private static final class Request {
        private final String method;
        private final URI uri;
        private final String accept;
        private final String userAgent;
        private final String authorization;
        private final String cookie;
        private final int bodyLength;

        private Request(HttpExchange exchange) throws IOException {
            method = exchange.getRequestMethod();
            uri = exchange.getRequestURI();
            accept = exchange.getRequestHeaders().getFirst("Accept");
            userAgent = exchange.getRequestHeaders().getFirst("User-Agent");
            authorization = exchange.getRequestHeaders().getFirst("Authorization");
            cookie = exchange.getRequestHeaders().getFirst("Cookie");
            bodyLength = exchange.getRequestBody().readAllBytes().length;
        }
    }

    private static final class MutableClock extends Clock {
        private volatile Instant current = NOW;

        private void setInstant(Instant instant) {
            current = instant;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return Clock.fixed(current, zone);
        }

        @Override
        public Instant instant() {
            return current;
        }
    }
}
