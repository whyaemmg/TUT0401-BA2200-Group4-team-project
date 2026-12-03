package org.example.cocktailcraft.use_case.view_custom_recipe;

import java.io.IOException;
import java.util.Optional;

import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.use_case.session.SessionDataAccessInterface;

public class ViewCustomRecipeInteractor
        implements ViewCustomRecipeInputBoundary {

    private final ViewCustomRecipeDataAccessInterface recipeDataAccess;
    private final SessionDataAccessInterface sessionDataAccess;
    private final ViewCustomRecipeOutputBoundary presenter;

    public ViewCustomRecipeInteractor(
            ViewCustomRecipeDataAccessInterface recipeDataAccess,
            SessionDataAccessInterface sessionDataAccess,
            ViewCustomRecipeOutputBoundary presenter) {

        this.recipeDataAccess = recipeDataAccess;
        this.sessionDataAccess = sessionDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(ViewCustomRecipeInputData inputData) {

        final String currentUserId =
                sessionDataAccess.getCurrentUserId();

        if (currentUserId == null || currentUserId.isBlank()) {
            presenter.prepareFailView(
                    "Please log in to view recipe details.");
            return;
        }

        if (inputData == null
                || inputData.getRecipeId() == null
                || inputData.getRecipeId().isBlank()) {
            presenter.prepareFailView(
                    "Invalid recipe selection.");
            return;
        }

        final ViewCustomRecipeOutputData outputData;

        try {
            final Optional<CustomRecipe> result =
                    recipeDataAccess.findById(
                            inputData.getRecipeId());

            if (result.isEmpty()) {
                presenter.prepareFailView(
                        "Recipe not found or access denied.");
                return;
            }

            final CustomRecipe recipe = result.get();

            if (!currentUserId.equals(recipe.getOwnerId())) {
                presenter.prepareFailView(
                        "Recipe not found or access denied.");
                return;
            }

            outputData = new ViewCustomRecipeOutputData(
                    recipe.getId(),
                    recipe.getName(),
                    recipe.getIngredients(),
                    recipe.getInstructions()
            );

        } catch (IOException exception) {
            presenter.prepareFailView(
                    "Unable to load recipe details.");
            return;
        }

        presenter.prepareSuccessView(outputData);
    }
}
