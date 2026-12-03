package org.example.cocktailcraft.interface_adapter.view_custom_recipe;

import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInputBoundary;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInputData;

public class ViewCustomRecipeController {

    private final ViewCustomRecipeInputBoundary interactor;

    public ViewCustomRecipeController(
            ViewCustomRecipeInputBoundary interactor) {
        this.interactor = interactor;
    }

    public void execute(String recipeId) {
        final ViewCustomRecipeInputData inputData =
                new ViewCustomRecipeInputData(recipeId);

        interactor.execute(inputData);
    }
}
