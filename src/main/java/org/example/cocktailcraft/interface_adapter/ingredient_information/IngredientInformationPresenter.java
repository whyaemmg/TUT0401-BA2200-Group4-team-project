package org.example.cocktailcraft.interface_adapter.ingredient_information;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationOutputBoundary;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationOutputData;

/** Captures one use case result on the lookup worker. */
final class IngredientInformationPresenter implements IngredientInformationOutputBoundary {
    private IngredientArticle article;
    private IngredientInformationException failure;

    @Override
    public void prepareSuccessView(IngredientInformationOutputData outputData) {
        article = outputData.getArticle();
    }

    @Override
    public void prepareFailView(IngredientInformationException error) {
        failure = error;
    }

    IngredientArticle getArticle() {
        return article;
    }

    IngredientInformationException getFailure() {
        return failure;
    }
}
