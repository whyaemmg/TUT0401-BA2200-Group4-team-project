package org.example.cocktailcraft.use_case.search.filter;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;

/** Leaf matching one selected flavor family. */
public final class FlavorFilter implements CocktailFilter {
    private final Tags.Flavor flavor;

    public FlavorFilter(Tags.Flavor flavor) {
        this.flavor = flavor;
    }

    @Override
    public boolean matches(Cocktail cocktail) {
        return cocktail.getTags().getFlavors().contains(flavor);
    }
}
