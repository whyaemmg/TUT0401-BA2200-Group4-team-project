package org.example.cocktailcraft.use_case.ingredient_information;

public interface IngredientInformationOutputBoundary {
    /**
     * Receives the article on the thread that executed the lookup.
     * @param outputData the result
     */
    void prepareSuccessView(IngredientInformationOutputData outputData);

    /**
     * Receives the failure on the thread that executed the lookup.
     * @param failure the typed failure, with a retry time when applicable
     */
    void prepareFailView(IngredientInformationException failure);
}
