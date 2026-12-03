package org.example.cocktailcraft.interface_adapter.view_custom_recipe;

import java.util.List;

import org.example.cocktailcraft.entity.RecipeIngredient;

public class ViewCustomRecipeState {

    private String recipeId = "";
    private String recipeName = "";
    private List<RecipeIngredient> ingredients = List.of();
    private String instructions = "";
    private String errorMessage = "";
    private boolean viewSuccessful;

    public String getRecipeId() {
        return recipeId;
    }

    public void setRecipeId(String recipeId) {
        this.recipeId = recipeId;
    }

    public String getRecipeName() {
        return recipeName;
    }

    public void setRecipeName(String recipeName) {
        this.recipeName = recipeName;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public void setIngredients(
            List<RecipeIngredient> ingredients) {
        this.ingredients = List.copyOf(ingredients);
    }

    public String getInstructions() {
        return instructions;
    }

    public void setInstructions(String instructions) {
        this.instructions = instructions;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isViewSuccessful() {
        return viewSuccessful;
    }

    public void setViewSuccessful(boolean viewSuccessful) {
        this.viewSuccessful = viewSuccessful;
    }
}
