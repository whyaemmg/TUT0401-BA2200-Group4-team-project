# Team Project
slides: https://docs.google.com/presentation/d/1Z_FPxDOBp3qFeE0LjRDOYW2eVLb7EWttIbNLZdTSLXI/edit?slide=id.p1#slide=id.p1

# Project Name

- CocktailCraft

## Team Information

- Team name: Team400
- TUT: 0401 BA2200 Group4

### Team Members

- Qinli Yang
- Enhao Tang
- Jiaqi Shen
- Wenqian Ling

---

## Project Description

CocktailCraft is a Java Swing desktop application for discovering, customizing,
and managing cocktail recipes. Users browse the bundled catalog, search by name,
base spirit, flavor, and alcohol content, and view recipe details. Local accounts
give each user a personal Profile with favourites and custom recipes that can be
reopened after restarting and signing in again. The catalog Details panel offers
localized ingredient information from Wikipedia for selected ingredients.

### Domain

- Food: drinks

---

## User Stories

### User Story 1 [Qinli]

As a user, I want to search for cocktails by name, base spirit, flavor, and/or
alcohol content so that I can find recipes that match my preferences.

### User Story 2 [Enhao]

As a user, I want to customize an existing cocktail recipe by changing its name, ingredients, quantities, units, and preparation instructions. I also want to save my custom recipes to my account and reopen them through My Custom Cocktails so that I can reuse and refine them later.

### User Story 3 [Jiaqi]
As a user, I want to register an account, log in and log out, and access my personal profile so that I can securely manage my account and revisit my favourite cocktails and customized recipes.
### User Story 4 [Wenqian]
As a user, I want to browse cocktails on the main page and view the details of the recipes that I'm interested so that I can decide which cocktails I would like to make.
### User Story 5 [Wenqian]
As a user, I want to save my favourite cocktails so that I can easily find and revisit them later.

### User Story 6 [Enhao]

As a user, I want to choose English, Simplified Chinese, or French when I start CocktailCraft so that I can use the interface and read built-in cocktail recipes in my preferred language.

---

## Use Cases

### Use Case 1 [Qinli]

**Inputs**

- An optional cocktail name.
- Zero or more selected base spirits.
- Zero or more selected flavor families.
- Zero or more selected alcohol-content ranges.

**Input Requirement**

The user must enter a name or select at least one base spirit, flavor, or alcohol-content range.

**Normal Flow**

1. The user enters a name and/or selects base spirits, flavors, or alcohol-content ranges on Home.
2. The user clicks Search.
3. The system finds matching cocktails. Name matching is case-insensitive and
   supports partial matches. Space-separated keywords must all occur in the name,
   in any order (for example, `gin tonic` matches `Gin & Tonic`). Within each
   dropdown, any selected option matches (OR). Name and selected filter categories
   must all be satisfied (AND). A dropdown with no selections adds no restriction.
4. The system displays matching cocktails using the existing Home list.
5. The user selects a list entry to open Cocktail Details.
6. The user can clear the search to return to catalog browsing.

**Alternative Flows**

- If all criteria are empty, the system requests a name or filter selection.
- If no cocktails match, the system displays “No cocktails found.”
- If the catalog cannot be accessed, the system reports the failure and allows retry.

### Use Case 2 [Enhao]

**Inputs**

- An existing recipe selected from Cocktail Details, or the user's saved Custom Recipe.
- A recipe name, ingredient names, quantities, units, and optional preparation instructions.

**Precondition**

The user is logged in.

**Normal Flow — Create a Custom Recipe**

1. The user opens Cocktail Details and clicks Customize.
2. The system displays an editable copy of the selected recipe.
3. The user changes the recipe name, add, remove, or replace ingredients, adjust quantities and units, and edit the preparation instructions.
4. The user clicks Save.
5. The system validates the input.
6. The system creates and saves a separate Custom Recipe associated with the current user.
7. The system displays the saved Custom Recipe.

**Normal Flow — View and Edit My Custom Cocktails**

1. The user opens My Custom Cocktails from Profile.
2. The system loads and displays the current user's saved Custom Recipes.
3. The user selects a Custom Recipe to view its details.
4. The user clicks Edit.
5. The system displays the recipe in an editable form.
6. The user modifies the recipe and clicks Save.
7. The system validates the input and saves the changes to the selected Custom Recipe.
8. The system displays the updated recipe.

**Alternative Flows**

- If the user is not logged in, the system asks them to log in before customizing.
- If the recipe name or an ingredient name is blank, the system asks the user to complete it.
- If a quantity is not a positive number or a unit is missing, the system asks the user to correct the input.
- If the recipe contains no ingredients, the system displays: "Please add at least one ingredient."
- If the user clicks Cancel, the system discards unsaved changes and returns to the recipe's details.
- If saving fails, the system displays an error message and preserves the user's input for retry.
- If loading fails, the system displays an error message and allows the user to retry.
- If the user has no saved Custom Recipes, the system displays: "You have no custom cocktails yet."

**Postconditions**

- A newly created Custom Recipe is saved separately from the original recipe and belongs to its creator.
- Editing an existing Custom Recipe updates that recipe.
- Only the creator can view and edit their Custom Recipes.
- Saved Custom Recipes remain available after restarting the application and logging in again.

### Use Case 3 [Jiaqi]

**Inputs**

- A username and password.
- A password confirmation when registering.

**Normal Flow — Log In, View Profile, and Log Out**

1. The system displays the Login page after language selection.
2. The user enters their username and password.
3. The user clicks **Log In**.
4. The system verifies the credentials.
5. The system starts the user's session and opens **Explore**.
6. The user selects **Profile** from the sidebar.
7. The system displays the user's username, saved favourites, and custom recipes.
8. The user selects a saved item.
9. The system displays the details of the selected item.
10. The user clicks **Log Out**.
11. The system clears the user's session and personal view state and returns to the Login page.

**Normal Flow — Register**

1. The user clicks **Create an account** on the Login page.
2. The system displays the registration form.
3. The user enters a username, password, and password confirmation.
4. The user clicks **Sign Up**.
5. The system validates the entries and saves the account.
6. The system clears the registration form and returns to the Login page.
7. The user signs in with the new credentials.

**Alternative Flows**

*Invalid sign-in details*

1. The user submits a blank field or an incorrect username or password.
2. The system displays a localized error and stays on the Login page.
3. The user can enter their credentials again and retry.

*Invalid registration details*

1. The user submits a blank field, mismatched passwords, or a username already in use.
2. The system displays a message for the specific problem and keeps the registration form open.
3. The user can correct the information and retry.

*Account storage error*

1. The user submits valid registration details.
2. The system displays a save error if it cannot save the account and keeps the registration form open.
3. The user can retry registration.

*Unreadable or invalid account file at startup*

1. The user selects a language at startup.
2. The system displays a load error and stops startup if it cannot read or validate the account file.

**Postconditions**

- Each saved account has a stable user ID.
- Users can access only their own favourites and custom recipes. Saved data is
  available after they restart the application and sign in again.
- The application starts signed out, and logging out clears the active session.

### Use Case 4 [Wenqian]
**INPUT**

Cocktail ID

**OUTPUT**

Cocktail details displyes

**PRECONDTION**

1. The application is running.
2. The user is on the main page.
   
**MAIN SUCCESS SCENARIO**

1. User browses the cocktails displayed on the main page.
2. User selects a cocktail.
3. The system retrieves the cocktail details using its ID.
4. The system displays the cocktail details to the user.
   
**EXTENSION**

1. The selected cocktail does not exist.
2. The system displays an error message.


### Use Case 5 [Wenqian]
**INPUT**

User ID and Cocktail ID

**OUTPUT**

Updated favourite status

**MAIN SUCCESS SCENARIO**

1. User selects the favourite button (heart icon) on a cocktail.
2. The system checks whether the cocktail is already in the user's favourites.
3. If it is not a favourite, the system adds it to the user's favourites.
4. If it is already a favourite, the system removes it.
5. The system updates the heart icon to reflect the new favourite status.
   
**EXTENSION**

1. The system cannot update the user's favourite list.
2. The system displays an error message.

### Use Case 6 [Enhao]

**Input**

A language selection: English, Simplified Chinese, or French.

**Output**

The interface and built-in cocktail recipes are displayed in the selected language.

**Normal Flow**

1. The user starts CocktailCraft.
2. The system displays the language selector.
3. The user selects a language and confirms their choice.
4. The system opens the sign-in page and uses the selected language throughout the current session.
5. When the user opens a built-in cocktail, the system displays its name, ingredients, units, and preparation instructions in the selected language.

**Alternative Flow**

- If the user cancels or closes the language selector, the application closes.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Qinli | The user enters a name and/or selects base spirits, flavor families, or alcohol-content ranges. Search updates the Home list with matching recipes that can be opened in Details. Clear restores browsing. Missing input, no matches, and catalog failure have distinct messages. |
| Enhao | The user customizes an existing cocktail recipe by changing its name, ingredients, quantities, units, and preparation instructions, then saves it as a separate Custom Recipe linked to their account. Through My Custom Cocktails, the user can list, reopen, and edit their saved recipes. Saved recipes remain available after restarting the application and logging in again. |
| Jiaqi | Users register, log in, and log out of local accounts with stable IDs. Each user's Profile shows their own favourites and custom recipes, which they can reopen after restarting and signing in again. In catalog Details, users can open localized Wikimedia ingredient information for supported ingredients. |
| Wenqian | The user clicks a cocktail, the system display the ingredients and instructions of it. The user click 'Favourite' button, then save this cocktail to home page.|
---

## Entities

### Entity 1

**Cocktail** — a bundled Bar Assistant recipe

- `id`
- `name`
- `ingredients`: a list of `RecipeIngredient`
- `tags`: `Tags` (base spirits and flavor families)
- `instructions`
- `abv`: recorded ABV, or `null` when unknown
- `glass`

### Entity 2

**RecipeIngredient**

- `ingredient`
- `amount`
- `unit`
- `catalogId` is optional. The catalog reader copies it from the bundled ingredient's
  `_id`, and localization preserves it while translating display text. Gson omits
  this transient field when saving custom ingredients, so their JSON still contains
  `ingredient`, `amount`, and `unit`.

### Entity 3

**User**

- `id`
- `name`
- `favourite`: IDs of favourite cocktails

### Entity 4

**CustomRecipe** — a user's variation of a cocktail

- `id`
- `ownerId`
- `originalCocktailId`
- `name`
- `ingredients`: a list of `RecipeIngredient`
- `instructions`

### Entity 5

**Tags**

- `baseSpirits`
- `flavors`

### Entity 6

**IngredientArticle** represents an immutable Wikipedia excerpt and its attribution.

- `title`
- `excerpt`
- `sourceUrl`
- `licenseName`
- `licenseUrl`
- `revisionId`

---

## API Usage

**API Name**

Wikimedia Action API

**Documentation**

[Query API](https://www.mediawiki.org/wiki/API:Query) ·
[TextExtracts](https://www.mediawiki.org/wiki/Extension:TextExtracts) ·
[Page information](https://www.mediawiki.org/wiki/API:Info)

**How it is used in the program**

The application uses the bundled Bar Assistant dataset for offline catalog data and
the Wikimedia Action API for live ingredient information. In catalog Details,
**Ingredient information** opens a Wikipedia excerpt in English, French, or
Simplified Chinese for strawberry, lemon, mint, ginger, cinnamon, pineapple juice,
orange juice, and grapefruit juice. The dialog credits Wikipedia contributors
and links to the source article and its CC BY-SA 4.0 licence.

Lookups run in the background to keep the interface responsive. They use only
selected public article titles, require internet access, and need no API key.
Personal account and recipe data stays on the device. If a lookup fails, the
application shows a localized error and the offline catalog remains available.

**Verification**

Direct Wikimedia Action API checks validated the three juice article mappings.
Live lookups through the application displayed the strawberry, pineapple juice,
orange juice, and grapefruit juice articles with attribution in all three
supported languages. Automated tests verify all 24 mappings using mock responses.

## Data Persistence

- `~/.cocktailcraft/users.json` stores accounts and ordered favourites. Each
  account has a stable user ID and a salted verifier for its password.
- `data/custom-recipes.json` stores custom recipes relative to the working
  directory. Each recipe is linked to its owner's user ID.
- These files stay on the local device. Users can reopen saved data after
  restarting and signing in again. The session lives in memory and ends on
  logout or when the application closes.
- If an account or favourite update fails to save, the application displays an
  error and keeps the previous saved state. An invalid or unreadable account
  file stops startup with a message.

### Verify save and reload

In IntelliJ, set the working directory to a disposable copy of the project and
use `-Duser.home=/absolute/path/to/temporary-home` as a VM option. Keep both
paths the same when restarting.

1. Register and sign in with a synthetic account. Favourite a catalog entry and
   save a copy through **Customize** with a neutral name such as `Sample recipe`.
2. Close and reopen the app. Confirm it opens at **Log In**, then sign in with the
   same account. Check **My Favourites** and **My recipes** for the saved entries.
3. Use **Log Out**, then register and sign in with a second synthetic account.
   Its Profile should start with empty favourites and custom recipes.

---

## Design Diagrams

### UML Class Diagram

#### Application startup

`Main` installs the theme, asks for a language, and uses `AppBuilder` to assemble the window.
The diagrams show selected members. `+` means public, `-` means private, and underlined members are static.

```mermaid
classDiagram
    class Main {
        +main(String[] args) void$
        -start() void$
    }
    class Theme {
        +install() void$
    }
    class LanguageSelection {
        +choose(Component parent) Language$
    }
    class AppBuilder {
        -I18n i18n
        -UserDataAccess userDataAccessObject
        +build() JFrame
    }
    Main ..> Theme : installs
    Main ..> LanguageSelection : chooses language
    Main ..> AppBuilder : builds window
```

#### Accounts and navigation

```mermaid
classDiagram
    direction LR
    class AppBuilder {
        +addLoginUseCase() AppBuilder
        +addSignupUseCase() AppBuilder
        +addProfileUseCase() AppBuilder
        +build() JFrame
    }
    class LoginView {
        -LoginController loginController
        -login() void
        +clearForm() void
    }
    class SignupView {
        -SignupController signupController
        -signup() void
        +clearForm() void
    }
    class ProfileView {
        -ProfileViewModel profileViewModel
        +showFavourites() void
        +showCustomRecipes() void
    }
    class SidebarView {
        -boolean signedIn
        +setActive(Destination active) void
        +setSignedInUser(String username) void
    }
    AppBuilder ..> LoginView : constructs
    AppBuilder ..> SignupView : constructs
    AppBuilder ..> ProfileView : constructs
    AppBuilder ..> SidebarView : constructs
```

#### Browsing, searching, and customizing recipes

```mermaid
classDiagram
    direction LR
    class AppBuilder {
        +addMainPageView() AppBuilder
        +addSearchView() AppBuilder
        +addCustomizeUseCase() AppBuilder
    }
    class MainPageView {
        -List~Cocktail~ displayedCocktails
        -Cocktail selectedCocktail
        -showDetails() void
    }
    class SearchView {
        -SearchController searchController
        -search() void
        +getSelectedBaseSpirits() Set~Tags.BaseSpirit~
        +getSelectedFlavors() Set~Tags.Flavor~
        +getSelectedAlcoholRanges() Set~Tags.AlcoholRange~
    }
    class CustomizeView {
        -CustomizeController controller
        -DefaultTableModel ingredientModel
        -saveRecipe() void
    }
    AppBuilder ..> MainPageView : constructs
    AppBuilder ..> SearchView : constructs
    AppBuilder ..> CustomizeView : constructs
    MainPageView o-- SearchView : contains search controls
```

In Clean Architecture, the view sends input through a controller to an interactor.
The interactor sends results through an output boundary to a presenter, which
updates the ViewModel. [Architecture handoff](docs/ARCHITECTURE.md)

Dependency Inversion means the use cases depend on interfaces for storage and
HTTP. `FileUserDataAccessObject` implements `UserDataAccess` for signup, login,
favourites, and Profile. `WikimediaApiClient` implements
`IngredientInformationDataAccessInterface`. `AppBuilder` supplies both implementations.

#### Search and Filter (Qinli)

<details>
<summary>Search criteria, use case, and catalog access</summary>

The controller passes the selected criteria to the interactor in one request. The interactor builds a filter and applies it to each cocktail. The catalog adapter keeps the successfully loaded recipes in its `cocktails` field. In the diagrams, `~` marks package-private methods. The enum types `BaseSpirit`, `Flavor`, and `AlcoholRange` belong to `Tags`.

```mermaid
classDiagram
    class SearchController {
        -SearchInputBoundary searchInteractor
        +execute(String name, Set~BaseSpirit~ baseSpirits) void
        +execute(String name, Set~BaseSpirit~ baseSpirits, Set~Flavor~ flavors, Set~AlcoholRange~ alcoholRanges) void
        +clear() void
    }
    class SearchInputData {
        -String name
        -Set~BaseSpirit~ baseSpirits
        -Set~Flavor~ flavors
        -Set~AlcoholRange~ alcoholRanges
        ~getName() String
        ~getBaseSpirits() Set~BaseSpirit~
        ~getFlavors() Set~Flavor~
        ~getAlcoholRanges() Set~AlcoholRange~
    }
    class SearchInputBoundary {
        <<interface>>
        +execute(SearchInputData searchInputData) void
        +clear() void
    }
    class SearchInteractor {
        -SearchDataAccessInterface searchDataAccessObject
        -SearchOutputBoundary searchPresenter
        +execute(SearchInputData searchInputData) void
        +clear() void
        -buildFilter(SearchInputData input) CocktailFilter
    }
    class SearchDataAccessInterface {
        <<interface>>
        +getAllCocktails() List~Cocktail~
    }
    class SearchCocktailDataAccessObject {
        -CocktailJsonReader reader
        -List~Cocktail~ cocktails
        +getAllCocktails() List~Cocktail~
    }
    class CocktailJsonReader {
        +readAll() List~Cocktail~
    }
    SearchController --> SearchInputBoundary
    SearchController ..> SearchInputData : creates
    SearchInteractor ..|> SearchInputBoundary
    SearchInteractor --> SearchDataAccessInterface
    SearchInteractor --> SearchOutputBoundary
    SearchCocktailDataAccessObject ..|> SearchDataAccessInterface
    SearchCocktailDataAccessObject --> CocktailJsonReader
```

</details>

<details>
<summary>Composite filters</summary>

`SearchInteractor.buildFilter()` places the name filter and each selected category under an `AndFilter`. Each selected category contains an `OrFilter`, so a recipe can match any selected option in that category.

```mermaid
classDiagram
    class CocktailFilter {
        <<interface>>
        +matches(Cocktail cocktail) boolean
    }
    class AndFilter {
        -List~CocktailFilter~ children
    }
    class OrFilter {
        -List~CocktailFilter~ children
    }
    class NameFilter {
        -String[] keywords
    }
    class BaseSpiritFilter {
        -BaseSpirit spirit
    }
    class FlavorFilter {
        -Flavor flavor
    }
    class AlcoholRangeFilter {
        -AlcoholRange range
    }
    CocktailFilter <|.. AndFilter
    CocktailFilter <|.. OrFilter
    CocktailFilter <|.. NameFilter
    CocktailFilter <|.. BaseSpiritFilter
    CocktailFilter <|.. FlavorFilter
    CocktailFilter <|.. AlcoholRangeFilter
    AndFilter o-- CocktailFilter : children
    OrFilter o-- CocktailFilter : children
```

</details>

<details>
<summary>Search results and display state</summary>

```mermaid
classDiagram
    class SearchOutputBoundary {
        <<interface>>
        +prepareSuccessView(SearchOutputData outputData) void
        +prepareFailureView(String errorMessage) void
    }
    class SearchOutputData {
        -List~Cocktail~ results
        -boolean searchPerformed
        +getResults() List~Cocktail~
        +isSearchPerformed() boolean
    }
    class SearchPresenter {
        -SearchViewModel searchViewModel
        +prepareSuccessView(SearchOutputData searchOutputData) void
        +prepareFailureView(String errorMessage) void
    }
    class SearchViewModel {
        -List~SearchViewModelListener~ listeners
        -SearchState state
        +getState() SearchState
        +setState(SearchState state) void
        +addListener(SearchViewModelListener listener) void
        +notifyStateChanged() void
    }
    class SearchState {
        -List~Cocktail~ results
        -String errorMessage
        -boolean searchPerformed
        +getResults() List~Cocktail~
        +setResults(List~Cocktail~ results) void
        +getErrorMessage() String
        +setErrorMessage(String errorMessage) void
        +isSearchPerformed() boolean
        +setSearchPerformed(boolean searchPerformed) void
    }
    class SearchViewModelListener {
        <<interface>>
        +stateChanged() void
    }
    SearchOutputBoundary ..> SearchOutputData
    SearchPresenter ..|> SearchOutputBoundary
    SearchPresenter --> SearchViewModel
    SearchViewModel --> SearchState
    SearchViewModel --> SearchViewModelListener : notifies
    MainPageView ..> SearchViewModelListener : registers callback
```

</details>

<details>
<summary><strong>Click Cocktail – View UML</strong></summary>

![Click UML](docs/ClickUML.png)

</details>

<details>
<summary><strong>Favourite Cocktail – View UML</strong></summary>

![Favourite UML](docs/FavouriteUML.png)

</details>


### Sequence Diagrams

```mermaid
sequenceDiagram
    participant Main
    participant EDT as Swing EDT
    participant Selector as LanguageSelection
    participant AppBuilder
    participant Window as JFrame
    Main->>EDT: Schedule application startup
    EDT->>EDT: Theme.install()
    EDT->>Selector: choose language
    Selector-->>EDT: English / 中文 / Français (or cancel → exit)
    EDT->>AppBuilder: add views and use cases, build()
    AppBuilder->>Window: Create window, show Login page
    EDT->>Window: setVisible(true)
```

### Click Cocktail

<details>
<summary>Click to expand</summary>

![Click Sequence Diagram](docs/ClickSequence.png)

</details>

### Favourite Cocktail

<details>
<summary>Click to expand</summary>

![Favourite Sequence Diagram](docs/FavouriteSequence.png)

</details>

### Search and Filter (Qinli)

<details>
<summary>Search, catalog loading, and result display</summary>

At startup, `AppBuilder` calls `SearchController.clear()` to load the full catalog. A successful load fills the cache. Subsequent searches and Clear reuse that list. If loading fails, the next request can retry.

```mermaid
sequenceDiagram
    actor User
    participant View as SearchView
    participant C as SearchController
    participant I as SearchInteractor
    participant D as SearchCocktailDataAccessObject
    participant R as CocktailJsonReader
    participant F as CocktailFilter
    participant P as SearchPresenter
    participant M as SearchViewModel
    participant Home as MainPageView callback
    User->>View: Click Search or press Enter
    View->>C: execute(name, baseSpirits, flavors, alcoholRanges)
    C->>I: execute(new SearchInputData(...))
    alt All criteria empty
        I->>P: prepareFailureView(missing input message)
    else At least one criterion
        I->>D: getAllCocktails()
        opt Catalog not cached
            D->>R: readAll()
            R-->>D: Recipes or read exception
        end
        alt Catalog available
            D-->>I: Cached list of cocktails
            I->>I: buildFilter(input)
            loop Each cocktail in the catalog
                I->>F: matches(cocktail)
                F-->>I: true or false
            end
            I->>P: prepareSuccessView(new SearchOutputData(results))
        else Read failed
            D-->>I: Read exception
            I->>P: prepareFailureView(catalog error message)
        end
    end
    P->>M: setState(state)
    P->>M: notifyStateChanged()
    M->>Home: stateChanged()
    Home->>M: getState()
    M-->>Home: SearchState
    Home-->>User: Matching recipes, no matches, or error
```

</details>

---

## How to Run

### Setup

1. Open the Maven project in IntelliJ IDEA.
2. Use JDK 11 or newer. Maven targets Java 11 APIs and bytecode with `--release 11`.
3. Reload the Maven project to download dependencies (Gson, FlatLaf, JUnit 5).
   The first build needs network access to Maven Central; later builds work offline.

### Launch the application

Run `org.example.cocktailcraft.app.Main`.

1. Choose English, 简体中文, or Français. Closing the selector exits the app.
2. Click **Create an account** to register, then enter your credentials on
   **Log In**. On later launches, sign in with the same local account.
3. The main window has a dark sidebar on the left (Explore, My Favourites,
   My recipes, Profile, the current language, and the signed-in user) and the
   pages on the right. The UI uses the [FlatLaf](https://www.formdev.com/flatlaf/)
   look and feel with a custom theme in `view/style/Theme.java`.

**Explore (Home)** shows the 663 bundled cocktails as a grid of cards with
name, glass icon, base spirits, flavor tags, and ABV. Above the grid is the
search bar and a filter card:

- Type part of a name and press Enter or click Search. Matching is
  case-insensitive and every keyword must appear, in any order:
  `gin tonic` finds `Gin & Tonic` and `Gin and Tonic`.
- Click tags in the Base spirits, Flavors, and Alcohol rows to filter. Within a
  row, any selected tag matches (OR); different rows and the name are combined
  with AND. Selected tags appear under "Selected:"; click a chip to remove it.
- Clear resets the name and every tag and restores the full catalog.
- A completely empty query asks for a name or filter. No matches shows
  "No cocktails found." If catalog loading fails, Home stays open with an error
  and Search or Clear retries.

Click a card to open its details panel with ingredients and instructions.
From there you can mark it as a favourite (♥) or click **Customize** to edit a
copy and save it as your own recipe.

For an eligible catalog recipe, click **Ingredient information** in Details.
A single supported ingredient opens directly. For multiple ingredients, select
an ingredient and click **Look up**. For example, open **Pimm’s Cup** and select
strawberry. [API usage](#api-usage)

**My Favourites**, **My recipes**, and **Profile** show the signed-in user's
favourites and custom recipes. Select an item to view it. Use **Edit recipe**
to reopen an owned custom recipe. **Log Out** on Profile clears the session
and returns to **Log In**. [Data persistence and restart check](#data-persistence)

### Search demo and verification

1. Search for `  dAiQuIrI  ` with Rum selected; check that Daiquiri appears.
2. Clear, select Gin and Rum, and search without a name. Check that Gin & Tonic,
   Daiquiri, and Long Island Ice Tea appear: either selected spirit is sufficient.
   Enter `long island` and search again to narrow the results by name.
3. Open a result and verify its details, then Clear and verify catalog browsing.
4. Search for `no-such-cocktail-xyz`; expect "No cocktails found."
5. Clear, then Search with no criteria; expect the missing-input message.
6. Select Bitter under Flavors and High (≥20%) under Alcohol; search for
   `negroni` with Gin selected. Negroni should appear and remain clickable.
7. Clear, select only Sweet and Fruity / Tropical. Results may match either
   flavor. Remove a chip under "Selected:" and check that the results update.

Alcohol ranges are below 10% (including 0%), 10% to below 20%, 20% and above,
and ABV not specified. The lowest range includes the 12 recipes recorded as 0% ABV.
These ranges use the source recipe ABV, not a measured serving strength.
Unknown ABV does not mean zero. Flavor families and their source tag
mapping are documented in [Search metadata](docs/ARCHITECTURE.md#search-metadata-flavor-families-and-alcohol-ranges).
Recipes with no mapped flavor tags do not match a selected flavor; they remain
available when no flavor is selected.

Search runs offline against the 663 bundled recipes. Its data-access failure is a
catalog failure, not a network/API failure.

### Verify dataset loading

Run `org.example.cocktailcraft.app.DataReadCheck`.

Expected output:

```text
Loaded cocktails: 663
Cocktail ID: daiquiri
Cocktail: Daiquiri
Light Rum: 60 ml
Lime juice: 22.5 ml
Simple Syrup: 22.5 ml
```

### Run tests and Checkstyle

From the project root:

```bash
mvn test
mvn verify
mvn -o -Djava.awt.headless=false clean verify
```

The full graphical build passed **405 tests** with zero failures, errors, skips,
or Checkstyle violations. It produced `target/TeamProject-1.0-SNAPSHOT.jar`.
Maven's offline mode (`-o`) requires the dependencies and plugins to be downloaded first.

Tests cover the existing use cases, local persistence, restart and account
isolation, localization, and ingredient IDs. A local mock server tests the
Wikimedia client. Tests with fake responses cover the use case, controller,
and Swing dialog, including stale responses and dialog positioning.
`DependencyRuleTest` checks the Clean Architecture dependency direction.

Some tests build Swing windows. On a machine without a display, run them under
a virtual display, for example `xvfb-run mvn test` on Linux.

Reports are in `target/checkstyle-result.xml` and `target/surefire-reports/`.
`target/` is ignored by Git. IntelliJ Build Project alone does not run Maven
tests or Checkstyle. The JAR built by `mvn verify` is not a standalone bundle
(Gson and FlatLaf are runtime dependencies), so launch from IntelliJ.

---

## Notes

- The Bar Assistant snapshot contains 663 recipes, 296 ingredient records, and
  8 auxiliary JSON files. Images are not bundled.
- [Dataset source/version](src/main/resources/bar-assistant/SOURCE.md) and
  [upstream license](src/main/resources/bar-assistant/LICENSE) are included.
- `cocktail-index.txt` lists recipe resource paths and must be regenerated if
  recipe files are added or removed.
- UI text lives in `src/main/resources/i18n/messages*.properties`; Chinese and
  French recipe translations are in `recipes_zh.json` and `recipes_fr.json`.
  See [Language support](docs/LANGUAGE.md).
- The structure follows the [course CA Login Lab](https://github.com/CSC207-2026F-UofT/ca-login/blob/main/LAB_INSTRUCTIONS.md).
- See [course checklist](docs/COURSE_REQUIREMENTS.md) for course requirements.

### Code ownership

All Java paths are relative to `src/main/java/org/example/cocktailcraft/`.

| Owner | Feature | Main packages |
|---|---|---|
| Qinli | Search & Filter | `use_case/search/` (with `filter/`), `interface_adapter/search/`, `view/search/` |
| Enhao | Customize, My Custom Cocktails, Language | `use_case/customize/`, `use_case/view_custom_recipe/` and their adapters/views, `view/language/` |
| Jiaqi | Sign Up, Login, Logout, Profile, local user persistence, Wikimedia Ingredient Information | `use_case/signup/`, `use_case/login/`, `use_case/logout/`, `use_case/profile/`, `use_case/session/` and their adapters/views. `data_access/FileUserDataAccessObject.java`, `data_access/UserDataAccess.java`, `data_access/remote/WikimediaApiClient.java`, `entity/IngredientArticle.java`, `use_case/ingredient_information/`, `interface_adapter/ingredient_information/`, `view/ingredient_information/`. |
| Wenqian | Browse, Details, Favourites | `view/browse/`, `use_case/click/`, `use_case/favourite/` and their adapters/views |

Shared code: `app/` (Main, AppBuilder), `entity/`, `data_access/`,
`view/navigation/` (sidebar), and `view/style/` (theme and shared components).
