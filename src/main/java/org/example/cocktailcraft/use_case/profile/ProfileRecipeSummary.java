package org.example.cocktailcraft.use_case.profile;

public final class ProfileRecipeSummary {

    private final String recipeId;
    private final String recipeName;

    public ProfileRecipeSummary(String recipeId,
                                String recipeName) {
        this.recipeId = recipeId;
        this.recipeName = recipeName;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public String getRecipeName() {
        return recipeName;
    }
}
