package org.example.cocktailcraft.use_case.search.filter;

import org.example.cocktailcraft.entity.Cocktail;

/** Component shared by individual search criteria and composite condition groups. */
public interface CocktailFilter {
    boolean matches(Cocktail cocktail);
}
