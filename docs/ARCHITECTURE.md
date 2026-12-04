# Minimal Shared Scaffold

The package structure follows the course
[CA Login example](https://github.com/CSC207-2026F-UofT/ca-login/blob/main/LAB_INSTRUCTIONS.md).
Only application startup, the opening Home layout, and the existing offline data
reader are implemented.

## Feature packages

`use_case`, `interface_adapter`, and `view` each contain four feature folders:
`search`, `customize`, `profile`, and `browse`.

Each use case group contains empty InputBoundary, InputData, Interactor,
OutputBoundary, OutputData, and DataAccessInterface declarations. Each adapter
group contains empty Controller, Presenter, ViewModel, and State declarations.
Owners define their contracts and implementation; there are no feature methods,
fields, inheritance relationships, or TODO flows in these starting files.

The opening Home layout uses `view/browse/MainPageView` and
`view/search/SearchView`. Other View folders are tracked with `.gitkeep`.
No Details, Login, Register, Profile, or Customize pages or navigation are provided.

## Working shared code

- Main schedules window construction on the Swing EDT.
- AppBuilder creates the JFrame and Home layout.
- Home displays a title, search controls, an inactive Profile button, and a catalog
  placeholder. All feature buttons are disabled and have no action listeners.
- The existing dataset, index, Entities, Reader, DataReadCheck, and Reader tests
  are unchanged. DataReadCheck loads the dataset; GUI startup does not.

## Extending the scaffold

Owners implement their own input/output contracts, business rules, adapters,
Views, concrete data access, and tests. AppBuilder connects completed components.
Coordinate shared Entity and Home layout changes. Keep Swing rendering in Views,
business rules in use cases, and concrete storage/HTTP code in data_access.
Navigation, API integration, and user-data persistence remain future owner work.

## Search & Filter

This section describes the implemented Search feature and supersedes the historical
scaffold descriptions above for Search. Other features retain their owners' code.

Search follows the course CA Login structure: a Controller creates InputData,
the Interactor validates and filters through an inward-facing data-access
interface, and the Presenter updates SearchState in the ViewModel. The existing
SearchViewModelListener interface implements the same observer approach as the
course example. Home listens for state changes and renders the results.

```mermaid
classDiagram
    SearchView --> SearchController
    SearchController --> SearchInputBoundary
    SearchInteractor ..|> SearchInputBoundary
    SearchInteractor --> SearchDataAccessInterface
    SearchCocktailDataAccessObject ..|> SearchDataAccessInterface
    SearchCocktailDataAccessObject --> CocktailJsonReader
    SearchInteractor --> SearchOutputBoundary
    SearchPresenter ..|> SearchOutputBoundary
    SearchPresenter --> SearchViewModel
    SearchViewModel --> SearchState
    SearchViewModel --> SearchViewModelListener : notifies
    MainPageView ..> SearchViewModelListener : registers callback
    MainPageView --> ClickController : selected result ID
```

The Interactor owns missing-input validation and builds a Composite filter tree.
The NameFilter leaf splits the name query on whitespace and requires every
keyword to occur in the cocktail name, ignoring case and word order; this allows
`gin tonic` to match `Gin & Tonic`. The use case has no Swing,
JSON, filesystem, or concrete DAO imports. The DAO owns lazy loading and caches an
immutable snapshot only after a successful read. The AppBuilder accepts a
SearchDataAccessInterface for wiring tests or another catalog implementation;
production uses the existing bundled JSON reader. This separation supports the
Dependency Inversion and Single Responsibility principles. The listener interface
provides observer notifications without coupling the Presenter to Swing widgets.

```mermaid
sequenceDiagram
    actor User
    participant View as SearchView
    participant Controller as SearchController
    participant Interactor as SearchInteractor
    participant DAO as SearchDataAccessInterface
    participant Presenter as SearchPresenter
    participant Model as SearchViewModel
    participant Home as MainPageView
    User->>View: Search or Enter
    View->>Controller: execute(name, spirits, flavors, alcohol ranges)
    Controller->>Interactor: execute(InputData)
    Interactor->>Interactor: Validate criteria
    alt Missing criteria
        Interactor->>Presenter: prepareFailureView(message)
    else Valid criteria
        Interactor->>DAO: getAllCocktails()
        alt Catalog available
            DAO-->>Interactor: Immutable catalog
            Interactor->>Interactor: Root AND: name keywords, spirit OR, flavor OR, ABV range OR
            Interactor->>Presenter: prepareSuccessView(results)
        else Read failure
            Interactor->>Presenter: prepareFailureView(retry message)
        end
    end
    Presenter->>Model: setState and notifyStateChanged
    Model-->>Home: stateChanged
    Home-->>User: Results, no matches, or error
```

Clear is an explicit controller/boundary operation: it loads the full catalog
without applying missing-input validation, then presents browsing state. Startup
uses the same operation. A startup read failure becomes display state instead of
aborting construction. After retry succeeds, Clear restores the recovered catalog
rather than the initially empty list. It also clears the current Home selection,
which keeps the existing Customize action from using a stale recipe.

Search results reuse Home's current list presentation; Search does not implement
a separate card design or change Details/Customize business rules. Home passes
the ID from the displayed results to the existing Details controller and passes
the same selected entity to the existing Customize action.

`CocktailListCellRenderer` adds a localized metadata summary to each Home/result
row: base spirits, up to two flavor tags with a `+N` overflow count, and recorded
ABV with a short range label. A row tooltip and accessible name include all flavors
and the full ABV range. Missing labels and unknown ABV are explicit; zero remains
0% in the Low range. The renderer resolves each row against `displayedCocktails`,
so filtering and Clear keep the name, metadata and selected recipe ID aligned.
The list model retains its existing name strings and the search use case is unchanged.

### Search metadata: flavor families and alcohol ranges

The Reader now retains optional source `abv` as a `Double` on Cocktail and maps
explicit source flavor tags into `Tags.Flavor`. SearchInputData retains immutable
snapshots of selected spirits, flavors, and alcohol ranges. The SearchController
keeps its existing two-argument execute overload for compatibility, and its new
four-argument overload passes all criteria to the Interactor. Existing Cocktail
and Tags constructors still work, with unknown ABV and an empty flavor set. Existing ingredient, base-spirit and instruction loading
remains unchanged.

| Flavor family | Source tags (case-insensitive) |
|---|---|
| Sweet | Sweet, Dessert |
| Sour / Citrus | Sour, Citrusy |
| Fruity / Tropical | Fruity, Tropical |
| Bitter | Bitter |
| Herbal / Floral | Herbal, Herbacious, Herbaceous, Floral, Minty |
| Smoky / Spicy | Smokey, Smoky, Spicy |
| Coffee / Nutty | Coffee, Nutty |
| Savory | Savory, Savoury, Briny |
| Dry | Dry |

Each recipe can belong to multiple families. Missing or null tags produce an
empty flavor set. Season, IBA status, recipe family and unrecognized tags do not
imply flavor. Original bundled JSON is not edited.

`Tags.AlcoholRange` classifies the recorded ABV percentage: LOW is at least 0
and less than 10, MEDIUM is at least 10 and less than 20,
and HIGH is at least 20 (up to 100). UNKNOWN represents a missing or null value,
not zero. These are application-defined intervals, not source categories.
Non-numeric, non-finite and out-of-range percentages are rejected as catalog
read failures. The pinned dataset yields 91 LOW (including 12 recorded as 0% ABV),
287 MEDIUM, 283 HIGH, and 2 UNKNOWN recipes.

Reader and domain tests cover boundaries, aliases, immutable sets, legacy
constructors, missing metadata, malformed metadata and the full 663-recipe
snapshot. Flavor metadata remains unknown when a source recipe has no explicit
flavor labels; it is not inferred from its ingredients.

The SearchView uses the same checkbox-popup behavior for all three dropdowns.
A small generic helper creates the options and selected-count labels; labels stay
in the View rather than the entity enums. Search and Enter share one submission
method. Clear resets all options and counts before calling the existing clear
use case. Loading failures leave the selected filters intact for retry.

The Interactor accepts any nonempty criterion: name, spirits, flavors, or alcohol
ranges. Every name keyword must match. Each dropdown uses OR between its selected
options, including base spirits; name and the selected categories use AND.
An empty menu adds no restriction. Unknown
ABV matches only UNKNOWN when a range is selected. Missing flavor metadata never
implies a flavor. Existing Home result rendering and Details/Customize selection
are reused without changing those features' business logic.

### Composite search filters

All filter classes live in `use_case.search.filter` and depend only on entities
and the Java standard library. `CocktailFilter` is the Component interface, with
one operation, `matches(Cocktail)`. `NameFilter`, `BaseSpiritFilter`, `FlavorFilter`,
and `AlcoholRangeFilter` are Leaves. Each categorical leaf represents one selected
option; the name leaf preserves the existing all-keyword text matching rule.

`AndFilter` and `OrFilter` are Composites: each implements `CocktailFilter` and
contains an immutable list of other `CocktailFilter` components. Their children
can be leaves or nested composites. Evaluation short-circuits on the first
failure for AND or the first match for OR.

```mermaid
classDiagram
    class CocktailFilter {
        <<interface>>
        +matches(Cocktail) boolean
    }
    CocktailFilter <|.. AndFilter
    CocktailFilter <|.. OrFilter
    CocktailFilter <|.. NameFilter
    CocktailFilter <|.. BaseSpiritFilter
    CocktailFilter <|.. FlavorFilter
    CocktailFilter <|.. AlcoholRangeFilter
    AndFilter *-- "0..*" CocktailFilter : children
    OrFilter *-- "0..*" CocktailFilter : children
    SearchInteractor ..> CocktailFilter : evaluates root
```

For each valid request, `SearchInteractor.buildFilter` creates a root `AndFilter`.
It adds a `NameFilter` if a name was entered, and an `OrFilter` for each nonempty
dropdown. Each OR group contains one leaf per selected option. For example,
selecting Gin/Rum and Sweet/Bitter yields `(Gin OR Rum) AND (Sweet OR Bitter)`.
The tree is built once per search and evaluated against each catalog entry in
catalog order; recipes matching multiple alternatives appear only once.

Empty dropdowns are omitted, since an empty OR group matches nothing. An empty
AND group matches everything, but completely empty search requests are rejected
before accessing the catalog. Clear still loads the unfiltered catalog directly.

### Search acceptance checks

| Behavior | Automated evidence |
|---|---|
| Source tags, aliases, missing values and all 663 recipes | SearchMetadataReaderTest |
| ABV boundaries, old constructors and immutable metadata | SearchClassificationTest |
| Multi-keyword names, alternative spirits, validation and read retry | SearchInteractorTest |
| Spirit/flavor/range OR, category AND, unknown versus known low/zero ABV and immutable criteria | SearchFilterTest |
| Recursive composites, short-circuiting, empty groups and immutable children | SearchCompositeFilterTest |
| Localized row metadata, flavor overflow, precise ABV and unknown versus zero | SearchResultRendererTest |
| Independent checkbox selection, deselection and count labels | SearchViewTest |
| Search/Enter, Clear, preserved filters on retry and correct result IDs | SearchIntegrationTest |
| Actual window filters Negroni, opens Details/Customize and returns Home | SearchIntegrationTest.windowPreservesFilteredRecipeAcrossDetailsAndCustomize |
| Startup navigation and new controls connected | AppBuilderTest |

The window tests use a real JFrame and are skipped in headless mode. On a desktop,
they can be run with the following command; no recipes are saved by these tests:

```bash
mvn test -Djava.awt.headless=false -Dtest=SearchIntegrationTest,AppBuilderTest \
  -Dcheckstyle.includes='**/search/**/*.java,**/AppBuilderTest.java'
```

The focused command checks Search code and the startup test, and deliberately
does not waive the team's full-repository Checkstyle requirement. Other owners'
existing style violations must be resolved before the normal unfiltered Maven
checks can pass. See README for the complete manual Search demo.
