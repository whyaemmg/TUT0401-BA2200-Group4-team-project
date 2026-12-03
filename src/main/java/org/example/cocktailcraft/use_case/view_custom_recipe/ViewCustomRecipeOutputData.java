package org.example.cocktailcraft.use_case.view_custom_recipe;

import java.util.List;

import org.example.cocktailcraft.entity.RecipeIngredient;

public class ViewCustomRecipeOutputData {

    private final String recipeId;
    private final String recipeName;
    private final List<RecipeIngredient> ingredients;
    private final String instructions;

    public ViewCustomRecipeOutputData(
            String recipeId,
            String recipeName,
            List<RecipeIngredient> ingredients,
            String instructions) {

        this.recipeId = recipeId;
        this.recipeName = recipeName;
        this.ingredients = List.copyOf(ingredients);
        this.instructions = instructions;
    }

    public String getRecipeId() {
        return recipeId;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public String getInstructions() {
        return instructions;
    }
}
