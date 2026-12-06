package org.example.cocktailcraft.use_case.ingredient_information;

public final class IngredientInformationInputData {
    private final String ingredientId;
    private final String languageCode;

    public IngredientInformationInputData(String ingredientId, String languageCode) {
        this.ingredientId = ingredientId;
        this.languageCode = languageCode;
    }

    String getIngredientId() {
        return ingredientId;
    }

    String getLanguageCode() {
        return languageCode;
    }
}
