package org.example.cocktailcraft.use_case.search;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.use_case.search.filter.AlcoholRangeFilter;
import org.example.cocktailcraft.use_case.search.filter.AndFilter;
import org.example.cocktailcraft.use_case.search.filter.BaseSpiritFilter;
import org.example.cocktailcraft.use_case.search.filter.CocktailFilter;
import org.example.cocktailcraft.use_case.search.filter.FlavorFilter;
import org.example.cocktailcraft.use_case.search.filter.NameFilter;
import org.example.cocktailcraft.use_case.search.filter.OrFilter;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;

/** Combines categories with AND and selected options within each category with OR. */
public class SearchInteractor implements SearchInputBoundary {
    private final SearchDataAccessInterface searchDataAccessObject;
    private final SearchOutputBoundary searchPresenter;

    public SearchInteractor(SearchDataAccessInterface searchDataAccessObject,
                            SearchOutputBoundary searchPresenter) {
        this.searchDataAccessObject = searchDataAccessObject;
        this.searchPresenter = searchPresenter;
    }

    @Override
    public void clear() {
        try {
            final List<Cocktail> catalog = searchDataAccessObject.getAllCocktails();
            searchPresenter.prepareSuccessView(new SearchOutputData(catalog, false));
        } catch (IOException | UncheckedIOException exception) {
            searchPresenter.prepareFailureView("Unable to load the cocktail catalog. Please try again.");
        }
    }

    @Override
    public void execute(SearchInputData searchInputData) {
        if (searchInputData.getName().isEmpty() && searchInputData.getBaseSpirits().isEmpty()
                && searchInputData.getFlavors().isEmpty() && searchInputData.getAlcoholRanges().isEmpty()) {
            searchPresenter.prepareFailureView("Please enter a cocktail name or select a filter.");
            return;
        }

        final List<Cocktail> candidates;
        try {
            candidates = searchDataAccessObject.getAllCocktails();
        } catch (IOException | UncheckedIOException exception) {
            searchPresenter.prepareFailureView("Unable to load the cocktail catalog. Please try again.");
            return;
        }

        final CocktailFilter filter = buildFilter(searchInputData);
        final List<Cocktail> results = new ArrayList<>();
        for (Cocktail cocktail : candidates) {
            if (filter.matches(cocktail)) {
                results.add(cocktail);
            }
        }
        searchPresenter.prepareSuccessView(new SearchOutputData(results));
    }

    /** Builds a root AND containing a name leaf and nonempty category OR groups. */
    private CocktailFilter buildFilter(SearchInputData input) {
        final List<CocktailFilter> categories = new ArrayList<>();
        if (!input.getName().isEmpty()) {
            categories.add(new NameFilter(input.getName()));
        }
        if (!input.getBaseSpirits().isEmpty()) {
            final List<CocktailFilter> spirits = new ArrayList<>();
            for (Tags.BaseSpirit spirit : input.getBaseSpirits()) {
                spirits.add(new BaseSpiritFilter(spirit));
            }
            categories.add(new OrFilter(spirits));
        }
        if (!input.getFlavors().isEmpty()) {
            final List<CocktailFilter> flavors = new ArrayList<>();
            for (Tags.Flavor flavor : input.getFlavors()) {
                flavors.add(new FlavorFilter(flavor));
            }
            categories.add(new OrFilter(flavors));
        }
        if (!input.getAlcoholRanges().isEmpty()) {
            final List<CocktailFilter> ranges = new ArrayList<>();
            for (Tags.AlcoholRange range : input.getAlcoholRanges()) {
                ranges.add(new AlcoholRangeFilter(range));
            }
            categories.add(new OrFilter(ranges));
        }
        return new AndFilter(categories);
    }

}
