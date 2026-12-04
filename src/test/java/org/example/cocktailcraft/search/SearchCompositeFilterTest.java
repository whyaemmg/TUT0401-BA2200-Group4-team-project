package org.example.cocktailcraft.search;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.use_case.search.filter.AlcoholRangeFilter;
import org.example.cocktailcraft.use_case.search.filter.AndFilter;
import org.example.cocktailcraft.use_case.search.filter.BaseSpiritFilter;
import org.example.cocktailcraft.use_case.search.filter.CocktailFilter;
import org.example.cocktailcraft.use_case.search.filter.FlavorFilter;
import org.example.cocktailcraft.use_case.search.filter.NameFilter;
import org.example.cocktailcraft.use_case.search.filter.OrFilter;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchCompositeFilterTest {
    private final Cocktail gin = new Cocktail("gin", "Gin & Tonic", List.of(),
            new Tags(Set.of(Tags.BaseSpirit.GIN), Set.of(Tags.Flavor.BITTER)), "", 15.0);
    private final Cocktail rum = new Cocktail("rum", "Rum Sour", List.of(),
            new Tags(Set.of(Tags.BaseSpirit.RUM), Set.of(Tags.Flavor.SOUR_CITRUS)), "", 25.0);
    private final Cocktail unknown = new Cocktail("unknown", "Unknown", List.of(), new Tags(Set.of()));

    @Test
    void compositeChildrenCanBeLeavesOrNestedComposites() {
        CocktailFilter filter = new OrFilter(List.of(
                new AndFilter(List.of(new BaseSpiritFilter(Tags.BaseSpirit.GIN),
                        new FlavorFilter(Tags.Flavor.BITTER))),
                new AndFilter(List.of(new BaseSpiritFilter(Tags.BaseSpirit.RUM),
                        new AlcoholRangeFilter(Tags.AlcoholRange.HIGH)))));
        assertTrue(filter.matches(gin));
        assertTrue(filter.matches(rum));
        assertFalse(filter.matches(unknown));
    }

    @Test
    void andStopsAfterTheFirstFailure() {
        CocktailFilter filter = new AndFilter(List.of(new BaseSpiritFilter(Tags.BaseSpirit.VODKA), cocktail -> {
            throw new AssertionError("AND must not evaluate later children after a failure");
        }));
        assertFalse(filter.matches(gin));
    }

    @Test
    void orStopsAfterTheFirstMatch() {
        CocktailFilter filter = new OrFilter(List.of(new BaseSpiritFilter(Tags.BaseSpirit.GIN), cocktail -> {
            throw new AssertionError("OR must not evaluate later children after a match");
        }));
        assertTrue(filter.matches(gin));
    }

    @Test
    void emptyAndMatchesAndEmptyOrDoesNot() {
        assertTrue(new AndFilter(List.of()).matches(gin));
        assertFalse(new OrFilter(List.of()).matches(gin));
    }

    @Test
    void compositesKeepSnapshotsOfTheirChildren() {
        List<CocktailFilter> children = new ArrayList<>();
        children.add(new BaseSpiritFilter(Tags.BaseSpirit.GIN));
        CocktailFilter and = new AndFilter(children);
        CocktailFilter or = new OrFilter(children);
        children.clear();
        children.add(new BaseSpiritFilter(Tags.BaseSpirit.RUM));
        assertTrue(and.matches(gin));
        assertTrue(or.matches(gin));
        assertFalse(and.matches(rum));
        assertFalse(or.matches(rum));
    }

    @Test
    void nameLeafRequiresEveryKeywordIgnoringCaseAndOrder() {
        CocktailFilter filter = new NameFilter("  TONIC\tgin  ");
        assertTrue(filter.matches(gin));
        assertFalse(filter.matches(rum));
        assertFalse(new NameFilter("gin rum").matches(gin));
    }

    @Test
    void missingMetadataMatchesOnlyAnExplicitUnknownRange() {
        assertTrue(new AlcoholRangeFilter(Tags.AlcoholRange.UNKNOWN).matches(unknown));
        assertFalse(new AlcoholRangeFilter(Tags.AlcoholRange.LOW).matches(unknown));
        assertFalse(new FlavorFilter(Tags.Flavor.SWEET).matches(unknown));
        assertFalse(new BaseSpiritFilter(Tags.BaseSpirit.GIN).matches(unknown));
    }
}
