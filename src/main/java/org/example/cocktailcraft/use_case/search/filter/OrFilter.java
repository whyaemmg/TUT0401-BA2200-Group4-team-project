package org.example.cocktailcraft.use_case.search.filter;

import org.example.cocktailcraft.entity.Cocktail;

import java.util.List;

/** Composite that requires any child to match; an empty group matches nothing. */
public final class OrFilter implements CocktailFilter {
    private final List<CocktailFilter> children;

    public OrFilter(List<CocktailFilter> children) {
        this.children = List.copyOf(children);
    }

    @Override
    public boolean matches(Cocktail cocktail) {
        for (CocktailFilter child : children) {
            if (child.matches(cocktail)) {
                return true;
            }
        }
        return false;
    }
}
