package org.example.cocktailcraft.interface_adapter.view_custom_recipe;

import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeOutputBoundary;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeOutputData;

public class ViewCustomRecipePresenter
        implements ViewCustomRecipeOutputBoundary {

    private final ViewCustomRecipeViewModel viewModel;

    public ViewCustomRecipePresenter(
            ViewCustomRecipeViewModel viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void prepareSuccessView(
            ViewCustomRecipeOutputData outputData) {

        final ViewCustomRecipeState state =
                new ViewCustomRecipeState();

        state.setRecipeId(outputData.getRecipeId());
        state.setRecipeName(outputData.getRecipeName());
        state.setIngredients(outputData.getIngredients());
        state.setInstructions(outputData.getInstructions());
        state.setViewSuccessful(true);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {

        final ViewCustomRecipeState state =
                new ViewCustomRecipeState();

        state.setErrorMessage(errorMessage);
        state.setViewSuccessful(false);

        viewModel.setState(state);
        viewModel.notifyStateChanged();
    }
}
