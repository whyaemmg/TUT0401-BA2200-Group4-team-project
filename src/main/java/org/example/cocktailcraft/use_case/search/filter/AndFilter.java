package org.example.cocktailcraft.use_case.search.filter;

import org.example.cocktailcraft.entity.Cocktail;

import java.util.List;

/** Composite that requires every child to match; an empty group imposes no restriction. */
public final class AndFilter implements CocktailFilter {
    private final List<CocktailFilter> children;

    public AndFilter(List<CocktailFilter> children) {
        this.children = List.copyOf(children);
    }

    @Override
    public boolean matches(Cocktail cocktail) {
        for (CocktailFilter child : children) {
            if (!child.matches(cocktail)) {
                return false;
            }
        }
        return true;
    }
}
