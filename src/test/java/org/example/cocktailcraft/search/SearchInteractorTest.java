package org.example.cocktailcraft.search;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.entity.Tags.AlcoholRange;
import org.example.cocktailcraft.entity.Tags.BaseSpirit;
import org.example.cocktailcraft.entity.Tags.Flavor;
import org.example.cocktailcraft.use_case.search.SearchDataAccessInterface;
import org.example.cocktailcraft.use_case.search.SearchInputData;
import org.example.cocktailcraft.use_case.search.SearchInteractor;
import org.example.cocktailcraft.use_case.search.SearchOutputBoundary;
import org.example.cocktailcraft.use_case.search.SearchOutputData;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchInteractorTest {
    private final Cocktail gin = cocktail("gin", "Gin Fizz", BaseSpirit.GIN);
    private final Cocktail rum = cocktail("rum", "Rum Fizz", BaseSpirit.RUM);
    private final Cocktail mixed = cocktail("mixed", "Long Island", BaseSpirit.GIN, BaseSpirit.RUM);
    private final List<Cocktail> catalog = List.of(gin, rum, mixed);
    private final RecordingPresenter presenter = new RecordingPresenter();

    @Test
    void matchesTrimmedPartialNameWithoutCaseSensitivity() {
        search("  FiZz  ", Set.of());
        assertEquals(List.of(gin, rum), presenter.results.getResults());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertTrue(presenter.results.isSearchPerformed());
    }

    @Test
    void searchesBySpiritWithoutName() {
        search("", Set.of(BaseSpirit.GIN));
        assertEquals(List.of(gin, mixed), presenter.results.getResults());
    }

    @Test
    void matchesAnySelectedSpiritWithoutDuplicatingMixedRecipes() {
        search("", Set.of(BaseSpirit.GIN, BaseSpirit.RUM));
        assertEquals(List.of(gin, rum, mixed), presenter.results.getResults());
    }

    @Test
    void combinesNameAndSpiritCriteria() {
        search("fizz", Set.of(BaseSpirit.RUM));
        assertEquals(List.of(rum), presenter.results.getResults());
    }

    @Test
    void noMatchesIsASuccessfulEmptyResult() {
        search("fizz", Set.of(BaseSpirit.TEQUILA));
        assertTrue(presenter.results.getResults().isEmpty());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
        assertTrue(presenter.results.isSearchPerformed());
    }

    @Test
    void clearReturnsTheFullCatalogInBrowsingStateWithoutSearchCriteria() {
        AtomicInteger reads = new AtomicInteger();
        SearchInteractor interactor = new SearchInteractor(() -> {
            reads.incrementAndGet();
            return catalog;
        }, presenter);

        interactor.clear();

        assertEquals(catalog, presenter.results.getResults());
        assertFalse(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
        assertEquals(1, reads.get());
    }

    @ParameterizedTest(name = "Clear failure and retry, unchecked={0}")
    @ValueSource(booleans = {false, true})
    void clearReportsReadFailureAndAllowsRetry(boolean unchecked) {
        AtomicInteger attempts = new AtomicInteger();
        SearchInteractor interactor = new SearchInteractor(() -> {
            if (attempts.getAndIncrement() == 0) {
                IOException failure = new IOException("Unavailable");
                if (unchecked) {
                    throw new UncheckedIOException(failure);
                }
                throw failure;
            }
            return catalog;
        }, presenter);

        interactor.clear();

        assertEquals("Unable to load the cocktail catalog. Please try again.", presenter.error);
        assertNull(presenter.results);
        assertEquals(1, presenter.failures);
        assertEquals(0, presenter.successes);

        interactor.clear();

        assertEquals(catalog, presenter.results.getResults());
        assertFalse(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(1, presenter.failures);
        assertEquals(1, presenter.successes);
        assertEquals(2, attempts.get());
    }

    @Test
    void clearAfterSearchRestoresAllRecipesAndBrowsingState() {
        SearchInteractor interactor = new SearchInteractor(() -> catalog, presenter);
        interactor.execute(new SearchInputData("gin", Set.of(BaseSpirit.GIN)));
        assertEquals(List.of(gin), presenter.results.getResults());
        assertTrue(presenter.results.isSearchPerformed());

        interactor.clear();

        assertEquals(catalog, presenter.results.getResults());
        assertFalse(presenter.results.isSearchPerformed());
        assertEquals(2, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void flavorOnlySearchMatchesAnySelectedFlavorOnceAndIgnoresEmptyCategories() {
        Cocktail sweet = taggedCocktail("Sweet", Set.of(), Set.of(Flavor.SWEET), null);
        Cocktail sour = taggedCocktail("Sour", Set.of(), Set.of(Flavor.SOUR_CITRUS), null);
        Cocktail both = taggedCocktail("Both", Set.of(), Set.of(Flavor.SWEET, Flavor.SOUR_CITRUS), null);
        Cocktail bitter = taggedCocktail("Bitter", Set.of(), Set.of(Flavor.BITTER), null);
        List<Cocktail> recipes = List.of(sour, bitter, both, sweet, gin);
        SearchInteractor interactor = new SearchInteractor(() -> recipes, presenter);

        interactor.execute(new SearchInputData("", Set.of(),
                Set.of(Flavor.SWEET, Flavor.SOUR_CITRUS), Set.of()));

        assertEquals(List.of(sour, both, sweet), presenter.results.getResults());
        assertTrue(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void alcoholOnlySearchMatchesAnySelectedRangeIncludingZeroButNotUnknown() {
        Cocktail zero = taggedCocktail("Zero", Set.of(), Set.of(), 0.0);
        Cocktail low = taggedCocktail("Low", Set.of(), Set.of(), 9.99);
        Cocktail medium = taggedCocktail("Medium", Set.of(), Set.of(), 10.0);
        Cocktail high = taggedCocktail("High", Set.of(), Set.of(), 20.0);
        SearchInteractor interactor = new SearchInteractor(() -> List.of(zero, medium, gin, high, low), presenter);

        interactor.execute(new SearchInputData("", Set.of(), Set.of(), Set.of(AlcoholRange.LOW, AlcoholRange.HIGH)));

        assertEquals(List.of(zero, high, low), presenter.results.getResults());
        assertTrue(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void requiresEveryCategoryWhileAcceptingAlternativesWithinEachCategory() {
        Cocktail ginMatch = taggedCocktail("Gin Fizz", Set.of(BaseSpirit.GIN), Set.of(Flavor.SOUR_CITRUS), 5.0);
        Cocktail rumMatch = taggedCocktail("Rum Fizz", Set.of(BaseSpirit.RUM), Set.of(Flavor.SWEET), 15.0);
        Cocktail mixedMatch = taggedCocktail("Mixed Fizz", Set.of(BaseSpirit.GIN, BaseSpirit.RUM),
                Set.of(Flavor.SWEET, Flavor.SOUR_CITRUS), 15.0);
        Cocktail wrongName = taggedCocktail("Gin Sour", Set.of(BaseSpirit.GIN), Set.of(Flavor.SWEET), 5.0);
        Cocktail wrongSpirit = taggedCocktail("Vodka Fizz", Set.of(BaseSpirit.VODKA), Set.of(Flavor.SWEET), 5.0);
        Cocktail wrongFlavor = taggedCocktail("Dry Fizz", Set.of(BaseSpirit.GIN), Set.of(Flavor.DRY), 5.0);
        Cocktail wrongRange = taggedCocktail("Strong Fizz", Set.of(BaseSpirit.GIN), Set.of(Flavor.SWEET), 25.0);
        List<Cocktail> recipes = List.of(wrongName, rumMatch, wrongSpirit,
                mixedMatch, wrongFlavor, ginMatch, wrongRange);
        SearchInteractor interactor = new SearchInteractor(() -> recipes, presenter);

        interactor.execute(new SearchInputData("fizz", Set.of(BaseSpirit.GIN, BaseSpirit.RUM),
                Set.of(Flavor.SWEET, Flavor.SOUR_CITRUS), Set.of(AlcoholRange.LOW, AlcoholRange.MEDIUM)));

        assertEquals(List.of(rumMatch, mixedMatch, ginMatch), presenter.results.getResults());
        assertTrue(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void validSearchOnAnEmptyCatalogReturnsAnEmptySearchResult() {
        SearchInteractor interactor = new SearchInteractor(List::of, presenter);

        interactor.execute(new SearchInputData("gin", Set.of()));

        assertTrue(presenter.results.getResults().isEmpty());
        assertTrue(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void clearOnAnEmptyCatalogReturnsAnEmptyBrowsingResult() {
        SearchInteractor interactor = new SearchInteractor(List::of, presenter);

        interactor.clear();

        assertTrue(presenter.results.getResults().isEmpty());
        assertFalse(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(1, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void consecutiveSearchesReplaceAllPreviousCriteria() {
        Cocktail sweetGin = taggedCocktail("Gin Fizz", Set.of(BaseSpirit.GIN), Set.of(Flavor.SWEET), 5.0);
        Cocktail sourGin = taggedCocktail("Gin Sour", Set.of(BaseSpirit.GIN), Set.of(Flavor.SOUR_CITRUS), 25.0);
        Cocktail sourRum = taggedCocktail("Rum Sour", Set.of(BaseSpirit.RUM), Set.of(Flavor.SOUR_CITRUS), 25.0);
        Cocktail sweetRum = taggedCocktail("Rum Sweet", Set.of(BaseSpirit.RUM), Set.of(Flavor.SWEET), 15.0);
        List<Cocktail> recipes = List.of(sweetGin, sourGin, sourRum, sweetRum);
        SearchInteractor interactor = new SearchInteractor(() -> recipes, presenter);

        interactor.execute(new SearchInputData("fizz", Set.of(BaseSpirit.GIN),
                Set.of(Flavor.SWEET), Set.of(AlcoholRange.LOW)));
        assertEquals(List.of(sweetGin), presenter.results.getResults());
        interactor.execute(new SearchInputData(null, null, null, Set.of(AlcoholRange.HIGH)));
        assertEquals(List.of(sourGin, sourRum), presenter.results.getResults());
        interactor.execute(new SearchInputData("", Set.of(), Set.of(Flavor.SWEET), Set.of()));
        assertEquals(List.of(sweetGin, sweetRum), presenter.results.getResults());
        interactor.execute(new SearchInputData("rum", Set.of(), Set.of(), Set.of()));
        assertEquals(List.of(sourRum, sweetRum), presenter.results.getResults());
        assertTrue(presenter.results.isSearchPerformed());
        assertNull(presenter.error);
        assertEquals(4, presenter.successes);
        assertEquals(0, presenter.failures);
    }

    @Test
    void rejectsBlankInputBeforeAccessingCatalog() {
        SearchInteractor interactor = new SearchInteractor(() -> {
            throw new AssertionError("Invalid input must not access the catalog");
        }, presenter);
        interactor.execute(new SearchInputData(" \t ", Set.of()));
        assertEquals("Please enter a cocktail name or select a filter.", presenter.error);
        assertNull(presenter.results);
        assertEquals(0, presenter.successes);
    }

    @Test
    void treatsNullCriteriaAsMissingInput() {
        search(null, null);
        assertEquals("Please enter a cocktail name or select a filter.", presenter.error);
        assertEquals(1, presenter.failures);
    }

    @Test
    void reportsCatalogFailureAndAllowsRetry() {
        AtomicInteger attempts = new AtomicInteger();
        SearchDataAccessInterface dao = () -> {
            if (attempts.getAndIncrement() == 0) {
                throw new IOException("Unavailable");
            }
            return catalog;
        };
        SearchInteractor interactor = new SearchInteractor(dao, presenter);
        interactor.execute(new SearchInputData("fizz", Set.of()));
        assertEquals("Unable to load the cocktail catalog. Please try again.", presenter.error);
        assertNull(presenter.results);
        interactor.execute(new SearchInputData("fizz", Set.of()));
        assertEquals(List.of(gin, rum), presenter.results.getResults());
        assertEquals(1, presenter.failures);
        assertEquals(1, presenter.successes);
        assertEquals(2, attempts.get());
    }

    @Test
    void reportsUncheckedIoFailure() {
        SearchInteractor interactor = new SearchInteractor(() -> {
            throw new UncheckedIOException(new IOException("Unavailable"));
        }, presenter);
        interactor.execute(new SearchInputData("gin", Set.of()));
        assertEquals("Unable to load the cocktail catalog. Please try again.", presenter.error);
        assertEquals(1, presenter.failures);
    }

    @Test
    void matchingDoesNotDependOnSystemLocale() {
        Locale original = Locale.getDefault();
        try {
            Locale.setDefault(Locale.forLanguageTag("tr-TR"));
            search("GIN", Set.of());
            assertEquals(List.of(gin), presenter.results.getResults());
        } finally {
            Locale.setDefault(original);
        }
    }

    @Test
    void matchesAllKeywordsAcrossConnectingWordsAndSymbols() {
        Cocktail symbol = cocktail("symbol", "Gin & Tonic", BaseSpirit.GIN);
        Cocktail word = cocktail("word", "Bright Orchard Gin and Tonic", BaseSpirit.GIN);
        Cocktail tonicOnly = cocktail("tonic", "Vodka Tonic", BaseSpirit.VODKA);
        List<Cocktail> recipes = List.of(symbol, word, tonicOnly, gin);
        SearchInteractor interactor = new SearchInteractor(() -> recipes, presenter);
        for (String query : List.of("gin tonic", "  GIN   TONIC  ", "tonic\tgin")) {
            interactor.execute(new SearchInputData(query, Set.of()));
            assertEquals(List.of(symbol, word), presenter.results.getResults(), query);
        }
    }

    @Test
    void keywordMatchingStillRequiresTheSelectedSpirit() {
        Cocktail ginTonic = cocktail("gin-tonic", "Gin & Tonic", BaseSpirit.GIN);
        SearchInteractor interactor = new SearchInteractor(() -> List.of(ginTonic), presenter);
        interactor.execute(new SearchInputData("gin tonic", Set.of(BaseSpirit.RUM)));
        assertTrue(presenter.results.getResults().isEmpty());
        interactor.execute(new SearchInputData("gin tonic", Set.of(BaseSpirit.GIN)));
        assertEquals(List.of(ginTonic), presenter.results.getResults());
    }

    private void search(String name, Set<BaseSpirit> spirits) {
        new SearchInteractor(() -> catalog, presenter).execute(new SearchInputData(name, spirits));
    }

    private static Cocktail cocktail(String id, String name, BaseSpirit... spirits) {
        return new Cocktail(id, name, List.of(), new Tags(Set.of(spirits)));
    }

    private static Cocktail taggedCocktail(String name, Set<BaseSpirit> spirits, Set<Flavor> flavors, Double abv) {
        return new Cocktail(name, name, List.of(), new Tags(spirits, flavors), "", abv);
    }

    private static final class RecordingPresenter implements SearchOutputBoundary {
        private SearchOutputData results;
        private String error;
        private int successes;
        private int failures;

        @Override
        public void prepareSuccessView(SearchOutputData outputData) {
            results = outputData;
            error = null;
            successes++;
        }

        @Override
        public void prepareFailureView(String errorMessage) {
            error = errorMessage;
            failures++;
        }
    }
}
