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

---

## API Usage

**API Name:** TheCocktailDB — planned.

**Documentation:** [Official API documentation](https://www.thecocktaildb.com/api.php)

**How it is used in the program:** Planned image lookup for Cocktail Details,
with matching and fallback behaviour owned by Wenqian. The bundled Bar Assistant
recipe remains the recipe source.

**API Name:** Course User API — planned.

**Documentation:** [Course Login example, db-user branch](https://github.com/CSC207-2026F-UofT/ca-login/tree/db-user)

**How it is used in the program:** Account storage for Sign Up and Login
(username and password), owned by Jiaqi.

The Bar Assistant dataset is a bundled offline snapshot; loading it does not
count as runtime external API usage.

---

## Design Diagrams

### UML Class Diagram

Application startup and page structure:

```mermaid
classDiagram
    class Main
    class Theme
    class LanguageSelection
    class AppBuilder
    class SidebarView
    class LoginView
    class SignupView
    class MainPageView
    class SearchView
    class ProfileView
    class CustomizeView
    Main ..> Theme : installs FlatLaf look and feel
    Main ..> LanguageSelection : asks for EN / 中文 / FR
    Main ..> AppBuilder : wires use cases on Swing EDT
    AppBuilder ..> SidebarView : constructs
    AppBuilder ..> LoginView : constructs
    AppBuilder ..> SignupView : constructs
    AppBuilder ..> MainPageView : constructs
    AppBuilder ..> ProfileView : constructs
    AppBuilder ..> CustomizeView : constructs
    MainPageView o-- SearchView : search bar and tag filters
```

Each use case follows Clean Architecture: View → Controller → InputBoundary →
Interactor → OutputBoundary → Presenter → ViewModel → View, with data access
behind a `DataAccessInterface` in `use_case/`. `DependencyRuleTest` checks the
dependency direction. See [architecture handoff](docs/ARCHITECTURE.md) for package details.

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

The Search sequence is documented in [Search architecture](docs/ARCHITECTURE.md#search--filter).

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
2. Sign up with a username and password, then log in.
3. The main window has a dark sidebar on the left (Explore, Favourites,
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

**Favourites**, **My recipes**, and **Profile** show the signed-in user's
favourite cocktails and custom recipes. Select one to view it; a custom recipe
can be reopened with Edit. Custom recipes are saved to
`data/custom-recipes.json` (relative to the working directory) and are loaded
again on the next start. Logout returns to the Login page.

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
```

Both commands run the team Checkstyle configuration during `validate` and then
the JUnit 5 tests. `mvn test` currently passes with no Checkstyle violations and
all 272 tests green. Tests cover every use case (Search, Click/Details,
Favourite, Customize, View Custom Recipe, Signup, Login, Logout, Profile),
language selection and recipe translations, account isolation, and the
Clean Architecture dependency rule.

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
| Jiaqi | Sign Up, Login, Logout, Profile | `use_case/signup/`, `login/`, `logout/`, `profile/`, `session/` and their adapters/views |
| Wenqian | Browse, Details, Favourites | `view/browse/`, `use_case/click/`, `use_case/favourite/` and their adapters/views |

Shared code: `app/` (Main, AppBuilder), `entity/`, `data_access/`,
`view/navigation/` (sidebar), and `view/style/` (theme and shared components).
