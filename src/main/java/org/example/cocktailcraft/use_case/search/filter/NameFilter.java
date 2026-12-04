package org.example.cocktailcraft.use_case.search.filter;

import org.example.cocktailcraft.entity.Cocktail;

import java.util.Locale;

/** Leaf requiring every whitespace-separated keyword to occur in the name, ignoring case. */
public final class NameFilter implements CocktailFilter {
    private final String[] keywords;

    public NameFilter(String query) {
        this.keywords = query.strip().toLowerCase(Locale.ROOT).split("\\s+");
    }

    @Override
    public boolean matches(Cocktail cocktail) {
        final String name = cocktail.getName().toLowerCase(Locale.ROOT);
        for (String keyword : keywords) {
            if (!name.contains(keyword)) {
                return false;
            }
        }
        return true;
    }
}
