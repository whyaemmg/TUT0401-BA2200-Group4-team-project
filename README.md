# Team Project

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
and managing cocktail recipes. Users will browse recipes, search by name, base
spirit, flavor, and alcohol content, view recipe details, save favourites, and create
personal recipe variations. A personal profile will provide access to each user's
favourites and customized recipes across application sessions.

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
INPUTS
- Username: The username entered by the user.
- Password: The password entered by the user.
- Confirm Password: Required only when registering a new account.
- Login, Sign Up, Profile, and Logout buttons.

MAIN SUCCESS SCENARIO
1. The user opens the Login page.
2. The user enters their username and password.
3. The user clicks the "Login" button.
4. The system verifies the username and password.
5. If the credentials are valid, the system logs the user in and establishes the current-user session.
6. The system navigates to the Home page after successful login.
7. The user can access their personal profile from the Home page, which displays their username and Favourite Cocktails.
8. When the user clicks "Logout", the system clears the current-user session and returns to the Login page.

EXTENSION

User does not have an account
  1. The user clicks the "Sign Up" button on the Login page.
  2. The system displays the Registration page.
  3. The user enters a username, password, and password confirmation.
  4. The user clicks the "Sign Up" button.
  5. The system checks that the required fields are completed, the passwords match, and the username is available.
  6. The system creates and saves the new account.
  7. The system displays a registration success message and returns to the Login page.
  8. The user continues from Step 2 of the Main Success Scenario.

Invalid username or password
  1. The system displays an error message indicating that the username or password is incorrect.
  2. The user can re-enter their credentials and try again.

Invalid registration information
  1. If the system cannot verify the account because the data service is unavailable, it displays an error message.
  2. The user remains on the Login page and can try again later.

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
4. The system opens the Home page and uses the selected language throughout the current session.
5. When the user opens a built-in cocktail, the system displays its name, ingredients, units, and preparation instructions in the selected language.

**Alternative Flow**

- If the user cancels or closes the language selector, the application closes.

---

## Minimal Viable Product (MVP)

| Team Member | MVP Use Case |
|-------------|--------------|
| Qinli | The user enters a name and/or selects base spirits, flavor families, or alcohol-content ranges. Search updates the Home list with matching recipes that can be opened in Details. Clear restores browsing. Missing input, no matches, and catalog failure have distinct messages. |
| Enhao | The user customizes an existing cocktail recipe by changing its name, ingredients, quantities, units, and preparation instructions, then saves it as a separate Custom Recipe linked to their account. Through My Custom Cocktails, the user can list, reopen, and edit their saved recipes. Saved recipes remain available after restarting the application and logging in again. |
| Jiaqi | The users register a new account, log in with their username and password, and access their personal profile to access saved cocktails. The system saves user account information so that users can log in again after restarting the application.|
| Wenqian | The user clicks a cocktail, the system display the ingredients and instructions of it. The user click 'Favourite' button, then save this cocktail to home page.|
---

## Entities

Existing fields and planned additions are distinguished below. Planned entities
and contracts require team agreement before implementation.

### Entity 1

**Cocktail — implemented minimal version**

- `id`
- `name`
- `ingredients`: a list of `RecipeIngredient`
- `tags`
- `instructions` 

### Entity 2
RecipeIngredient
- ingredient
- unit
- amount
### Entity 3
User
- userId
- userName
- favourite
---

## API Usage

**API Name:** TheCocktailDB — planned; not implemented.

**Documentation:** [Official API documentation](https://www.thecocktaildb.com/api.php)

**How it is used in the program:** Planned image lookup for Cocktail Details,
with matching and fallback behaviour owned by Wenqian. The bundled Bar Assistant
recipe remains the recipe source. Exact API integration is still pending.

**API Name:** Course User API — candidate; not implemented.

**Documentation:** [Course Login example, db-user branch](https://github.com/CSC207-2026F-UofT/ca-login/tree/db-user)

**How it is used in the program:** Jiaqi will investigate Account persistence.
The example demonstrates username/password operations, but documentation for
associated-JSON Save/Load/Update still needs to be found. Storage of Favourites
and Custom Recipes through this API is not assumed.

The Bar Assistant dataset is a bundled offline snapshot; loading it does not
constitute runtime external API usage. User-data persistence is also outstanding.

---

## Design Diagrams

### UML Class Diagram

Current startup structure (individual use case classes are empty):

```mermaid
classDiagram
    class Main
    class AppBuilder
    class MainPageView
    class SearchView
    Main ..> AppBuilder : starts on Swing EDT
    AppBuilder ..> MainPageView : constructs
    AppBuilder ..> SearchView : constructs
    MainPageView o-- SearchView : opening search controls
```

Feature-specific diagrams will be added by their owners as implementations grow.
See [architecture handoff](docs/ARCHITECTURE.md) for the current package structure.

### Sequence Diagrams

```mermaid
sequenceDiagram
    participant Main
    participant EDT as Swing EDT
    participant AppBuilder
    participant Window as JFrame
    Main->>EDT: Schedule application startup
    EDT->>AppBuilder: build()
    AppBuilder->>Window: Create window with opening Home layout
    AppBuilder-->>EDT: Return window
    EDT->>Window: setVisible(true)
```

The Search sequence is documented in [Search architecture](docs/ARCHITECTURE.md#search--filter).
Other feature sequences remain owner-maintained.

---

## How to Run

### Setup

1. Open the Maven project in IntelliJ IDEA.
2. Use JDK 11 or newer. Maven targets Java 11 APIs and bytecode with `--release 11`.
3. Reload the Maven project to download dependencies.

### Launch the application

Run `org.example.cocktailcraft.app.Main`.

Home loads the bundled cocktail catalog through the Search use case. Enter a
partial name or select options in the Base spirits, Flavors, and Alcohol content
checkbox dropdowns, then click Search or press Enter. Each dropdown supports
multiple selections and displays the selected count. Matching is case-insensitive;
every name keyword must match. Within each dropdown, selected spirits, flavors,
or alcohol ranges are alternatives (OR); different categories are combined with AND.
Keywords do not have to be adjacent: `gin tonic` finds `Gin & Tonic` and `Gin and Tonic`.
Results use the same list as Home. Select a result to pass its ID to Details.
Each row shows its name, base spirits, up to two flavor tags, and recorded ABV
with a Low/Medium/High label. Additional flavors appear as `+N`; hover over the row
for all flavors and the ABV range. Missing metadata is explicitly labelled, and
unknown ABV is distinct from 0%. These summaries follow the chosen interface language.
Clear resets the name and all three dropdowns and restores the full catalog.

A completely empty query requests a name or filter. No matches displays "No cocktails found."
If catalog loading fails, Home stays open with an error. Retry Search with criteria,
or click Clear to retry loading the full catalog. Successful reads are cached for
the application session; failed reads are retried on the next request.

### Search demo and verification

1. Search for `  dAiQuIrI  ` with Rum selected; check that Daiquiri appears.
2. Clear, select Gin and Rum, and search without a name. Check that Gin & Tonic,
   Daiquiri, and Long Island Ice Tea appear: either selected spirit is sufficient.
   Enter `long island` and search again to narrow the results by name.
3. Select a result and verify its Details, then Clear and verify catalog browsing.
4. Search for `no-such-cocktail-xyz`; expect "No cocktails found."
5. Clear, then Search with no criteria; expect the missing-input message.
6. Select Bitter under Flavors and 20% ABV and above under Alcohol content; search
   for `negroni` with Gin selected. Negroni should appear and remain clickable.
7. Clear, select only Sweet and Fruity / Tropical, then Search. Results may match
   either flavor. Clear again and verify that all dropdown counts are reset.

Alcohol options are below 10% (including 0%), 10% to below 20%, 20% and above,
and ABV not specified. The lowest range includes the 12 recipes recorded as 0% ABV.
These ranges use the source recipe ABV, not a measured serving strength.
Unknown ABV does not mean zero. Flavor families and their source tag
mapping are documented in [Search metadata](docs/ARCHITECTURE.md#search-metadata-flavor-families-and-alcohol-ranges).
Recipes with no mapped flavor tags do not match a selected flavor; they remain
available when the flavor menu has no selection.

Search runs offline against the 663 bundled recipes. Its data-access failure is a
catalog failure, not a network/API failure. Runtime API integration belongs to the
other feature owners.

Run the focused Search tests and Checkstyle checks:

```bash
mvn test -Djava.awt.headless=true -Dtest='Search*Test' \
  -Dcheckstyle.includes='**/search/**/*.java,**/SearchCocktailDataAccessObject.java,**/CocktailJsonReader.java,**/Cocktail.java,**/Tags.java'
```

Tests cover matching, collection isolation, state transitions, Enter and Clear,
correct Details/Customize selection after filtering, startup failure and retry,
DAO caching, flavor/ABV classification and range boundaries, multi-select filters,
and searches against the actual bundled catalog. The focused command
limits Checkstyle to Search and its metadata Reader/entities; normal project
checks below still apply. See the
[Search architecture](docs/ARCHITECTURE.md#search--filter) for dependency and
sequence diagrams.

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

The check loads the full dataset once, then prints Daiquiri as a known sample.
It is a separate dataset smoke check. Home also loads this catalog through the
Search use case, without making network requests.

### Run shared checks

From the project root:

```bash
mvn test
mvn verify
```

Both commands run the team Checkstyle configuration during `validate`.
`mvn verify` also builds the JAR. IntelliJ Build Project alone does not necessarily
run Maven tests or Checkstyle. The opening-window test is skipped in headless environments.

Reports are in `target/checkstyle-result.xml` and `target/surefire-reports/`.
`target/` is ignored by Git. The JAR is not a standalone executable bundle; Gson
remains a runtime dependency. Use IntelliJ for launching at this stage.

---

## Notes

### Local dataset and shared scaffold status

- The Bar Assistant snapshot contains 663 recipes, 296 ingredient records, and
  8 auxiliary JSON files. Images are not bundled.
- [Dataset source/version](src/main/resources/bar-assistant/SOURCE.md) and
  [upstream license](src/main/resources/bar-assistant/LICENSE) are included.
- `CocktailJsonReader.readAll()` returns a new unmodifiable `List<Cocktail>` per call;
  it does not cache, search, or save user data.
- `cocktail-index.txt` lists recipe resource paths and must be regenerated if recipe
  files are added or removed. The separate Daiquiri example is not counted twice.
- Existing Entity mapping covers ID, name, and ingredient name/amount/unit only;
  instructions/description are shared follow-up work.
- Implemented shared code includes Main/AppBuilder, the opening Home layout,
  offline JSON reading, JUnit checks, and Checkstyle. The four feature groups
  contain empty CA declarations; their Views and behaviour remain owner work.
- The structure follows the [course CA Login Lab](https://github.com/CSC207-2026F-UofT/ca-login/blob/main/LAB_INSTRUCTIONS.md).
- See [course checklist](docs/COURSE_REQUIREMENTS.md) for outstanding requirements.

### Temporary Team Guide — Remove Before Final Submission

> This section is a temporary handoff guide. Remove it before final submission.
> The four feature packages contain **empty class/interface declarations only**:
> no fields, constructors, methods, business logic, or feature wiring.
> Owners may change or remove these starting files as their use cases require.

#### Ownership

All Java paths below are relative to `src/main/java/org/example/cocktailcraft/`.
Each owner completes their feature's use case classes, adapters, Views, concrete
data access implementation, and tests.

| Owner | Feature | Packages and Views |
|---|---|---|
| Qinli | Search & Filter | `use_case/search/`, `interface_adapter/search/`, `view/search/`. `SearchView.java` supports name input and base-spirit, flavor, and ABV dropdowns, Search, Enter, and Clear; see the Search documentation above. |
| Enhao | Customize | `use_case/customize/`, `interface_adapter/customize/`, `view/customize/`. The View folder is empty, tracked with `.gitkeep`. |
| Jiaqi | Profile and Account | `use_case/profile/`, `interface_adapter/profile/`, `view/profile/`. The View folder is empty, tracked with `.gitkeep`. |
| Wenqian | Browse, Details, and Favourites | `use_case/browse/`, `interface_adapter/browse/`, `view/browse/`. `MainPageView.java` currently contains only the opening Home layout. Other Views are not created yet. |

Owners decide whether to split their feature into additional use cases. No
Login, Details, Favourite, or Customize page has been implemented for them.

#### Starting files and their intended purpose

`<Feature>` means Search, Customize, Profile, or Browse. Every feature has the
same starting filenames. These declarations do not define final contracts.

| Package | File | Intended purpose when implemented |
|---|---|---|
| `use_case/<feature>/` | `<Feature>InputBoundary.java` | Entry interface for the use case. |
| `use_case/<feature>/` | `<Feature>InputData.java` | Data submitted to the use case. |
| `use_case/<feature>/` | `<Feature>Interactor.java` | Validation and business rules. |
| `use_case/<feature>/` | `<Feature>OutputBoundary.java` | Interface for reporting the outcome. |
| `use_case/<feature>/` | `<Feature>OutputData.java` | Data returned by a successful use case. |
| `use_case/<feature>/` | `<Feature>DataAccessInterface.java` | Storage operations required by the use case; implemented by a concrete DAO in `data_access/`. |
| `interface_adapter/<feature>/` | `<Feature>Controller.java` | Converts View input into a use case request. |
| `interface_adapter/<feature>/` | `<Feature>Presenter.java` | Converts use case output into display state. |
| `interface_adapter/<feature>/` | `<Feature>ViewModel.java` | Exposes display state and update notifications. |
| `interface_adapter/<feature>/` | `<Feature>State.java` | Holds fields displayed by the View. |

#### Implemented shared files

| File / location | What already works and what it is for |
|---|---|
| `app/Main.java` | Starts the application on the Swing EDT. |
| `app/AppBuilder.java` | Creates the JFrame and opening Home layout. Add completed feature wiring here later. |
| `view/browse/MainPageView.java` | Displays the Home title, search area, inactive Profile button, and catalog placeholder. No catalog behaviour. |
| `view/search/SearchView.java` | Collects name, base-spirit, flavor, and ABV selections and calls the Search controller; Clear resets every selection and restores browsing. |
| `entity/Cocktail.java` | Stores ID, name, and ingredients. |
| `entity/RecipeIngredient.java` | Stores ingredient name, amount (currently String), and unit. |
| `data_access/CocktailJsonReader.java` | Reads one recipe or the indexed dataset into shared Entities; no searching, caching, or saving. |
| `app/DataReadCheck.java` | Loads 663 recipes and prints Daiquiri as a smoke check. It is not Search. |
| `src/main/resources/bar-assistant/` | Bundled JSON dataset, resource index, license, and source/version information. |
| `src/test/java/` and `src/test/resources/` | Check Reader behaviour, basic dependency direction, and the opening window. Individual feature tests still need to be written. |
| `pom.xml` and `config/checkstyle/checkstyle.xml` | Shared dependencies, Java 11 compilation, JUnit execution, and style checks. |

#### Coordinate before changing shared code

- **Entities and dataset access — everyone:** agree before changing Entity fields,
  constructors, quantity types, or the Reader. Reuse the existing dataset; decide
  together how completed features will access the loaded catalog.
- **Home and result cards — Qinli and Wenqian:** coordinate changes to the opening
  Home/search area, shared result display, and passing a cocktail ID to Details.
- **Personal collections — Jiaqi, Enhao, and Wenqian:** agree on user identity and
  Save/Load contracts. Jiaqi owns Profile composition, Enhao owns Custom Recipes,
  and Wenqian owns Favourites.
- **Application wiring and build — everyone:** coordinate AppBuilder, dependency,
  and Checkstyle changes. Runtime API integration and user-data persistence are
  not implemented. Each owner adds their own tests and submits reviewed PRs.

**End of temporary guide — remove before final submission.**
