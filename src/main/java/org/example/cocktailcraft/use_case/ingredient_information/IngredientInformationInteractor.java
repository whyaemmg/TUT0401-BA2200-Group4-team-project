package org.example.cocktailcraft.use_case.ingredient_information;

import org.example.cocktailcraft.entity.IngredientArticle;
import org.example.cocktailcraft.use_case.ingredient_information.IngredientInformationException.Reason;

public final class IngredientInformationInteractor implements IngredientInformationInputBoundary {
    private final IngredientInformationDataAccessInterface ingredientDataAccess;
    private final IngredientInformationOutputBoundary presenter;

    public IngredientInformationInteractor(IngredientInformationDataAccessInterface ingredientDataAccess,
                                           IngredientInformationOutputBoundary presenter) {
        this.ingredientDataAccess = ingredientDataAccess;
        this.presenter = presenter;
    }

    @Override
    public void execute(IngredientInformationInputData inputData) {
        if (inputData == null || inputData.getIngredientId() == null || inputData.getIngredientId().isBlank()) {
            presenter.prepareFailView(new IngredientInformationException(Reason.UNSUPPORTED_INGREDIENT));
            return;
        }
        if (inputData.getLanguageCode() == null || inputData.getLanguageCode().isBlank()) {
            presenter.prepareFailView(new IngredientInformationException(Reason.UNSUPPORTED_LANGUAGE));
            return;
        }

        final IngredientArticle article;
        try {
            article = ingredientDataAccess.getArticle(inputData.getIngredientId(), inputData.getLanguageCode());
        } catch (IngredientInformationException exception) {
            presenter.prepareFailView(exception);
            return;
        }
        presenter.prepareSuccessView(new IngredientInformationOutputData(article));
    }
}
