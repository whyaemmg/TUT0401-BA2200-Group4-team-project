package org.example.cocktailcraft.use_case.ingredient_information;

public interface IngredientInformationInputBoundary {
    /**
     * Looks up an ingredient synchronously. Call off the event-dispatch thread in a GUI.
     * @param inputData the catalog ingredient and requested language
     */
    void execute(IngredientInformationInputData inputData);
}
