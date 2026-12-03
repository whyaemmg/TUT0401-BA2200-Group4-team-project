package org.example.cocktailcraft.use_case.view_custom_recipe;

public interface ViewCustomRecipeOutputBoundary {

    void prepareSuccessView(
            ViewCustomRecipeOutputData outputData);

    void prepareFailView(String errorMessage);
}
