package org.example.cocktailcraft.use_case.search.filter;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;

/** Leaf matching one selected base spirit. */
public final class BaseSpiritFilter implements CocktailFilter {
    private final Tags.BaseSpirit spirit;

    public BaseSpiritFilter(Tags.BaseSpirit spirit) {
        this.spirit = spirit;
    }

    @Override
    public boolean matches(Cocktail cocktail) {
        return cocktail.getTags().getBaseSpirits().contains(spirit);
    }
}
