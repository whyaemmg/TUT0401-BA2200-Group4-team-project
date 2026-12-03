package org.example.cocktailcraft.view_custom_recipe;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeController;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipePresenter;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeState;
import org.example.cocktailcraft.interface_adapter.view_custom_recipe.ViewCustomRecipeViewModel;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInputBoundary;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeInputData;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeOutputData;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class ViewCustomRecipeInterfaceAdapterTest {

    @Test
    void controllerExecuteTest() {
        final AtomicInteger executeCount =
                new AtomicInteger();

        final AtomicReference<ViewCustomRecipeInputData>
                receivedInputData = new AtomicReference<>();

        final ViewCustomRecipeInputBoundary interactor =
                inputData -> {
                    receivedInputData.set(inputData);
                    executeCount.incrementAndGet();
                };

        final ViewCustomRecipeController controller =
                new ViewCustomRecipeController(interactor);

        controller.execute("recipe-1");

        assertEquals(1, executeCount.get());
        assertNotNull(receivedInputData.get());

        assertEquals("recipe-1",
                receivedInputData.get().getRecipeId());
    }

    @Test
    void initialStateTest() {
        final ViewCustomRecipeViewModel viewModel =
                new ViewCustomRecipeViewModel();

        assertEmptyState(viewModel.getState());
    }

    @Test
    void presenterSuccessTest() {
        final ViewCustomRecipeViewModel viewModel =
                new ViewCustomRecipeViewModel();

        final ViewCustomRecipePresenter presenter =
                new ViewCustomRecipePresenter(viewModel);

        final AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addListener(() -> {
            assertSuccessState(viewModel.getState());
            notificationCount.incrementAndGet();
        });

        presenter.prepareSuccessView(createOutputData());

        assertEquals(1, notificationCount.get());
    }

    @Test
    void presenterFailureTest() {
        final ViewCustomRecipeViewModel viewModel =
                new ViewCustomRecipeViewModel();

        final ViewCustomRecipePresenter presenter =
                new ViewCustomRecipePresenter(viewModel);

        final AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addListener(() -> {
            final ViewCustomRecipeState state =
                    viewModel.getState();

            assertFailureState(
                    state,
                    "Recipe not found or access denied."
            );

            notificationCount.incrementAndGet();
        });

        presenter.prepareFailView(
                "Recipe not found or access denied.");

        assertEquals(1, notificationCount.get());
    }

    @Test
    void failureClearsPreviousDetailsTest() {
        final ViewCustomRecipeViewModel viewModel =
                new ViewCustomRecipeViewModel();

        final ViewCustomRecipePresenter presenter =
                new ViewCustomRecipePresenter(viewModel);

        presenter.prepareSuccessView(createOutputData());

        final ViewCustomRecipeState previousState =
                viewModel.getState();

        assertSuccessState(previousState);

        presenter.prepareFailView(
                "Please log in to view recipe details.");

        final ViewCustomRecipeState currentState =
                viewModel.getState();

        assertNotSame(previousState, currentState);

        assertFailureState(
                currentState,
                "Please log in to view recipe details."
        );
    }

    @Test
    void successClearsPreviousErrorTest() {
        final ViewCustomRecipeViewModel viewModel =
                new ViewCustomRecipeViewModel();

        final ViewCustomRecipePresenter presenter =
                new ViewCustomRecipePresenter(viewModel);

        presenter.prepareFailView(
                "Unable to load recipe details.");

        assertFailureState(
                viewModel.getState(),
                "Unable to load recipe details."
        );

        presenter.prepareSuccessView(createOutputData());

        assertSuccessState(viewModel.getState());
    }

    @Test
    void multipleListenersTest() {
        final ViewCustomRecipeViewModel viewModel =
                new ViewCustomRecipeViewModel();

        final AtomicInteger firstListener =
                new AtomicInteger();

        final AtomicInteger secondListener =
                new AtomicInteger();

        viewModel.addListener(
                () -> firstListener.incrementAndGet());

        viewModel.addListener(
                () -> secondListener.incrementAndGet());

        viewModel.notifyStateChanged();

        assertEquals(1, firstListener.get());
        assertEquals(1, secondListener.get());
    }

    @Test
    void clearStateTest() {
        final ViewCustomRecipeViewModel viewModel =
                new ViewCustomRecipeViewModel();

        final ViewCustomRecipePresenter presenter =
                new ViewCustomRecipePresenter(viewModel);

        presenter.prepareSuccessView(createOutputData());

        final ViewCustomRecipeState previousState =
                viewModel.getState();

        final AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addListener(() -> {
            assertEmptyState(viewModel.getState());
            notificationCount.incrementAndGet();
        });

        viewModel.clearState();

        assertNotSame(previousState, viewModel.getState());
        assertEmptyState(viewModel.getState());
        assertEquals(1, notificationCount.get());
    }

    private ViewCustomRecipeOutputData createOutputData() {
        return new ViewCustomRecipeOutputData(
                "recipe-1",
                "Recipe A",
                List.of(
                        new RecipeIngredient(
                                "Orange Juice", "100", "ml")
                ),
                "Sample instructions."
        );
    }

    private void assertSuccessState(
            ViewCustomRecipeState state) {

        assertEquals("recipe-1", state.getRecipeId());
        assertEquals("Recipe A", state.getRecipeName());

        assertEquals("Sample instructions.",
                state.getInstructions());

        assertEquals(1, state.getIngredients().size());

        final RecipeIngredient ingredient =
                state.getIngredients().get(0);

        assertEquals("Orange Juice",
                ingredient.getIngredient());

        assertEquals("100", ingredient.getAmount());
        assertEquals("ml", ingredient.getUnit());

        assertEquals("", state.getErrorMessage());
        assertTrue(state.isViewSuccessful());
    }

    private void assertFailureState(
            ViewCustomRecipeState state,
            String expectedErrorMessage) {

        assertEquals("", state.getRecipeId());
        assertEquals("", state.getRecipeName());
        assertTrue(state.getIngredients().isEmpty());
        assertEquals("", state.getInstructions());

        assertEquals(expectedErrorMessage,
                state.getErrorMessage());

        assertFalse(state.isViewSuccessful());
    }

    private void assertEmptyState(
            ViewCustomRecipeState state) {

        assertEquals("", state.getRecipeId());
        assertEquals("", state.getRecipeName());
        assertTrue(state.getIngredients().isEmpty());
        assertEquals("", state.getInstructions());
        assertEquals("", state.getErrorMessage());
        assertFalse(state.isViewSuccessful());
    }
}
