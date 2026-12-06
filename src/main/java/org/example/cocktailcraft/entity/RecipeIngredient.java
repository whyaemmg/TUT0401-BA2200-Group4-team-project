package org.example.cocktailcraft.entity;

public class RecipeIngredient {
    private final String ingredient;
    private final String amount;
    private final String unit;
    private final transient String catalogId;

    public RecipeIngredient(String ingredient, String amount, String unit) {
        this(ingredient, amount, unit, null);
    }

    public RecipeIngredient(String ingredient, String amount, String unit, String catalogId) {
        this.ingredient = ingredient;
        this.amount = amount;
        this.unit = unit;
        this.catalogId = catalogId;
    }

    public String getIngredient() {
        return ingredient;
    }

    public String getName() {
        return ingredient;
    }

    public String getAmount() {
        return amount;
    }

    public String getUnit() {
        return unit;
    }

    /** Returns the bundled catalog ID, or null for ingredients without one. */
    public String getCatalogId() {
        return catalogId;
    }
}
