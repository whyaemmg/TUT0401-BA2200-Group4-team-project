package org.example.cocktailcraft.entity;

import java.net.URI;
import java.util.Objects;

/** A plain-text ingredient excerpt and its source attribution. */
public final class IngredientArticle {
    private final String title;
    private final String excerpt;
    private final URI sourceUrl;
    private final String licenseName;
    private final URI licenseUrl;
    private final long revisionId;

    public IngredientArticle(String title, String excerpt, URI sourceUrl, String licenseName,
                             URI licenseUrl, long revisionId) {
        this.title = requireText(title);
        this.excerpt = requireText(excerpt);
        this.sourceUrl = Objects.requireNonNull(sourceUrl);
        this.licenseName = requireText(licenseName);
        this.licenseUrl = Objects.requireNonNull(licenseUrl);
        if (revisionId <= 0) {
            throw new IllegalArgumentException("An article revision is required.");
        }
        this.revisionId = revisionId;
    }

    public String getTitle() {
        return title;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public URI getSourceUrl() {
        return sourceUrl;
    }

    public String getLicenseName() {
        return licenseName;
    }

    public URI getLicenseUrl() {
        return licenseUrl;
    }

    public long getRevisionId() {
        return revisionId;
    }

    private static String requireText(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Article text is required.");
        }
        return value;
    }
}
