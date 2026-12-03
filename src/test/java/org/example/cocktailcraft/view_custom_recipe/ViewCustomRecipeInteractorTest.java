package org.example.cocktailcraft.view_custom_recipe;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.example.cocktailcraft.data_access.InMemorySessionDataAccessObject;
import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeDataAccessInterface;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInputData;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInteractor;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeOutputBoundary;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeOutputData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

public class ViewCustomRecipeInteractorTest {

    private InMemorySessionDataAccessObject session;
    private TestPresenter presenter;
    private ViewCustomRecipeInteractor interactor;

    @BeforeEach
    void setUp() {
        session = new InMemorySessionDataAccessObject();
        presenter = new TestPresenter();

        final Map<String, CustomRecipe> recipes = Map.of(
                "recipe-1",
                createRecipe("recipe-1", "user-1", "Recipe A"),
                "recipe-2",
                createRecipe("recipe-2", "user-1", "Recipe A"),
                "recipe-3",
                createRecipe("recipe-3", "user-2", "Recipe B")
        );

        final ViewCustomRecipeDataAccessInterface dataAccess =
                recipeId -> Optional.ofNullable(recipes.get(recipeId));

        interactor = new ViewCustomRecipeInteractor(
                dataAccess,
                session,
                presenter
        );
    }

    @Test
    void successfulRetrievalTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertSuccess("recipe-1", "Recipe A");

        final ViewCustomRecipeOutputData outputData =
                presenter.outputData;

        assertEquals("Sample instructions.",
                outputData.getInstructions());

        assertEquals(1, outputData.getIngredients().size());

        final RecipeIngredient ingredient =
                outputData.getIngredients().get(0);

        assertEquals("Orange Juice", ingredient.getIngredient());
        assertEquals("100", ingredient.getAmount());
        assertEquals("ml", ingredient.getUnit());
    }

    @Test
    void unauthenticatedUserTest() {
        interactor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertFailure(
                "Please log in to view recipe details.");
    }

    @Test
    void nullInputTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(null);

        assertFailure("Invalid recipe selection.");
    }

    @Test
    void nullRecipeIdTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData(null));

        assertFailure("Invalid recipe selection.");
    }

    @Test
    void emptyRecipeIdTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData(""));

        assertFailure("Invalid recipe selection.");
    }

    @Test
    void blankRecipeIdTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData("   "));

        assertFailure("Invalid recipe selection.");
    }

    @Test
    void nonexistentRecipeTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData("unknown-recipe"));

        assertFailure(
                "Recipe not found or access denied.");
    }

    @Test
    void anotherUsersRecipeTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-3"));

        assertFailure(
                "Recipe not found or access denied.");
    }

    @Test
    void duplicateRecipeNamesTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertSuccess("recipe-1", "Recipe A");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-2"));

        assertSuccess("recipe-2", "Recipe A");
    }

    @Test
    void storageFailureTest() {
        session.setCurrentUserId("user-1");

        final ViewCustomRecipeDataAccessInterface failingDataAccess =
                recipeId -> {
                    throw new IOException("Storage unavailable.");
                };

        final ViewCustomRecipeInteractor failingInteractor =
                new ViewCustomRecipeInteractor(
                        failingDataAccess,
                        session,
                        presenter
                );

        failingInteractor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertFailure("Unable to load recipe details.");
    }

    @Test
    void requestAfterLogoutTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertSuccess("recipe-1", "Recipe A");

        session.clearSession();

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertFailure(
                "Please log in to view recipe details.");
    }

    @Test
    void switchAuthenticatedUserTest() {
        session.setCurrentUserId("user-1");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertSuccess("recipe-1", "Recipe A");

        session.setCurrentUserId("user-2");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-1"));

        assertFailure(
                "Recipe not found or access denied.");

        interactor.execute(
                new ViewCustomRecipeInputData("recipe-3"));

        assertSuccess("recipe-3", "Recipe B");
    }

    private CustomRecipe createRecipe(
            String recipeId,
            String ownerId,
            String recipeName) {

        return new CustomRecipe(
                recipeId,
                ownerId,
                "original-1",
                recipeName,
                List.of(
                        new RecipeIngredient(
                                "Orange Juice", "100", "ml")
                ),
                "Sample instructions."
        );
    }

    private void assertSuccess(
            String expectedId,
            String expectedName) {

        assertNull(presenter.errorMessage);
        assertNotNull(presenter.outputData);

        assertEquals(expectedId,
                presenter.outputData.getRecipeId());

        assertEquals(expectedName,
                presenter.outputData.getRecipeName());
    }

    private void assertFailure(String expectedMessage) {
        assertNull(presenter.outputData);
        assertEquals(expectedMessage, presenter.errorMessage);
    }

    private static class TestPresenter
            implements ViewCustomRecipeOutputBoundary {

        private ViewCustomRecipeOutputData outputData;
        private String errorMessage;

        @Override
        public void prepareSuccessView(
                ViewCustomRecipeOutputData outputData) {

            this.outputData = outputData;
            this.errorMessage = null;
        }

        @Override
        public void prepareFailView(String errorMessage) {
            this.outputData = null;
            this.errorMessage = errorMessage;
        }
    }
}
