package org.example.cocktailcraft.use_case.view_custom_recipe;

public class ViewCustomRecipeInputData {

    private final String recipeId;

    public ViewCustomRecipeInputData(String recipeId) {
        this.recipeId = recipeId;
    }

    public String getRecipeId() {
        return recipeId;
    }
}
