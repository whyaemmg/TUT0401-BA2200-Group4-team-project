package org.example.cocktailcraft.use_case.ingredient_information;

import java.time.Instant;
import java.util.Optional;

public final class IngredientInformationException extends Exception {
    public enum Reason {
        UNSUPPORTED_INGREDIENT,
        UNSUPPORTED_LANGUAGE,
        NOT_FOUND,
        AMBIGUOUS_ARTICLE,
        EMPTY_EXTRACT,
        INVALID_RESPONSE,
        API_ERROR,
        HTTP_ERROR,
        RATE_LIMITED,
        SERVICE_UNAVAILABLE,
        NETWORK_ERROR,
        TIMEOUT,
        INTERRUPTED
    }

    private final Reason reason;
    private final Instant retryAt;

    public IngredientInformationException(Reason reason) {
        this(reason, null);
    }

    public IngredientInformationException(Reason reason, Instant retryAt) {
        super("Ingredient information lookup failed: " + reason);
        this.reason = reason;
        this.retryAt = retryAt;
    }

    public Reason getReason() {
        return reason;
    }

    public Optional<Instant> getRetryAt() {
        return Optional.ofNullable(retryAt);
    }
}
