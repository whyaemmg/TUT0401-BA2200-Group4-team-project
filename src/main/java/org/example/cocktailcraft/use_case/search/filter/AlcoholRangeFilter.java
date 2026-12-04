package org.example.cocktailcraft.use_case.search.filter;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;

/** Leaf matching one selected alcohol-content range, including explicitly unknown ABV. */
public final class AlcoholRangeFilter implements CocktailFilter {
    private final Tags.AlcoholRange range;

    public AlcoholRangeFilter(Tags.AlcoholRange range) {
        this.range = range;
    }

    @Override
    public boolean matches(Cocktail cocktail) {
        return cocktail.getAlcoholRange() == range;
    }
}
