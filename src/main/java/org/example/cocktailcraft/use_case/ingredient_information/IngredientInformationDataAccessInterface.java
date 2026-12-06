package org.example.cocktailcraft.use_case.ingredient_information;

import org.example.cocktailcraft.entity.IngredientArticle;

public interface IngredientInformationDataAccessInterface {
    /**
     * Retrieves the article for a supported catalog ingredient ID and language code.
     * @param ingredientId the catalog ID
     * @param languageCode the requested language code
     * @return the attributed article excerpt
     * @throws IngredientInformationException if the lookup fails
     */
    IngredientArticle getArticle(String ingredientId, String languageCode) throws IngredientInformationException;
}
