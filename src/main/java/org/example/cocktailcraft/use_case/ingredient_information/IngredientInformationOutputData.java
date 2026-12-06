package org.example.cocktailcraft.use_case.ingredient_information;

import org.example.cocktailcraft.entity.IngredientArticle;

public final class IngredientInformationOutputData {
    private final IngredientArticle article;

    public IngredientInformationOutputData(IngredientArticle article) {
        this.article = article;
    }

    public IngredientArticle getArticle() {
        return article;
    }
}
