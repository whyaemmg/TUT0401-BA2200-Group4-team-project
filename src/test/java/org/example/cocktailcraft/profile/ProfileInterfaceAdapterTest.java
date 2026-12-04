package org.example.cocktailcraft.profile;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import org.example.cocktailcraft.interface_adapter.profile.ProfileController;
import org.example.cocktailcraft.interface_adapter.profile.ProfilePresenter;
import org.example.cocktailcraft.interface_adapter.profile.ProfileState;
import org.example.cocktailcraft.interface_adapter.profile.ProfileViewModel;
import org.example.cocktailcraft.use_case.profile.ProfileInputBoundary;
import org.example.cocktailcraft.use_case.profile.ProfileOutputData;
import org.example.cocktailcraft.use_case.profile.ProfileInputData;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertNotNull;


public class ProfileInterfaceAdapterTest {

    @Test
    void controllerExecuteTest() {
        final AtomicInteger executeCount = new AtomicInteger();

        final AtomicReference<ProfileInputData> receivedInputData =
                new AtomicReference<>();

        final ProfileInputBoundary interactor = inputData -> {
            receivedInputData.set(inputData);
            executeCount.incrementAndGet();
        };

        final ProfileController controller =
                new ProfileController(interactor);

        controller.execute("user-1");

        assertEquals(1, executeCount.get());
        assertNotNull(receivedInputData.get());
        assertEquals("user-1",
                receivedInputData.get().getUserId());
    }

    @Test
    void initialStateTest() {
        final ProfileViewModel viewModel =
                new ProfileViewModel();

        assertEmptyState(viewModel.getState());
    }

    @Test
    void presenterSuccessTest() {
        final ProfileViewModel viewModel =
                new ProfileViewModel();

        final ProfilePresenter presenter =
                new ProfilePresenter(viewModel);

        final AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addListener(() -> {
            final ProfileState state = viewModel.getState();

            assertEquals("alice", state.getUsername());
            assertEquals(List.of("Item A"),
                    state.getFavouriteNames());
            assertEquals(1, state.getCustomRecipes().size());

            assertEquals("recipe-1",
                    state.getCustomRecipes().get(0).getRecipeId());

            assertEquals("Recipe A",
                    state.getCustomRecipes().get(0).getRecipeName());
            assertTrue(state.isProfileSuccessful());
            assertEquals("", state.getErrorMessage());

            notificationCount.incrementAndGet();
        });

        presenter.prepareSuccessView(createOutputData());

        assertEquals(1, notificationCount.get());
    }

    @Test
    void presenterFailureTest() {
        final ProfileViewModel viewModel =
                new ProfileViewModel();

        final ProfilePresenter presenter =
                new ProfilePresenter(viewModel);

        final AtomicInteger notificationCount =
                new AtomicInteger();

        viewModel.addListener(() -> {
            final ProfileState state = viewModel.getState();

            assertEquals("", state.getUsername());
            assertTrue(state.getFavouriteNames().isEmpty());
            assertTrue(state.getCustomRecipes().isEmpty());
            assertFalse(state.isProfileSuccessful());

            assertEquals(
                    "Unable to load profile information.",
                    state.getErrorMessage()
            );

            notificationCount.incrementAndGet();
        });

        presenter.prepareFailView(
                "Unable to load profile information.");

        assertEquals(1, notificationCount.get());
    }

    @Test
    void failureClearsPreviousProfileTest() {
        final ProfileViewModel viewModel =
                new ProfileViewModel();

        final ProfilePresenter presenter =
                new ProfilePresenter(viewModel);

        presenter.prepareSuccessView(createOutputData());

        final ProfileState previousState =
                viewModel.getState();

        assertEquals("alice", previousState.getUsername());
        assertTrue(previousState.isProfileSuccessful());

        presenter.prepareFailView(
                "Please log in to view your profile.");

        final ProfileState currentState =
                viewModel.getState();

        assertNotSame(previousState, currentState);
        assertEquals("", currentState.getUsername());
        assertTrue(currentState.getFavouriteNames().isEmpty());
        assertTrue(currentState.getCustomRecipes().isEmpty());
        assertFalse(currentState.isProfileSuccessful());

        assertEquals(
                "Please log in to view your profile.",
                currentState.getErrorMessage()
        );
    }

    @Test
    void successClearsPreviousErrorTest() {
        final ProfileViewModel viewModel =
                new ProfileViewModel();

        final ProfilePresenter presenter =
                new ProfilePresenter(viewModel);

        presenter.prepareFailView(
                "Unable to load profile information.");

        assertEquals(
                "Unable to load profile information.",
                viewModel.getState().getErrorMessage()
        );

        presenter.prepareSuccessView(createOutputData());

        final ProfileState state = viewModel.getState();

        assertEquals("alice", state.getUsername());
        assertEquals(List.of("Item A"),
                state.getFavouriteNames());
        assertEquals(1, state.getCustomRecipes().size());

        assertEquals("recipe-1",
                state.getCustomRecipes().get(0).getRecipeId());

        assertEquals("Recipe A",
                state.getCustomRecipes().get(0).getRecipeName());
        assertEquals("", state.getErrorMessage());
        assertTrue(state.isProfileSuccessful());
    }

    @Test
    void multipleListenersTest() {
        final ProfileViewModel viewModel =
                new ProfileViewModel();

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
        final ProfileViewModel viewModel =
                new ProfileViewModel();

        final ProfilePresenter presenter =
                new ProfilePresenter(viewModel);

        presenter.prepareSuccessView(createOutputData());

        final ProfileState previousState =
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

    private ProfileOutputData createOutputData() {
        return new ProfileOutputData(
                "alice",
                List.of("cocktail-1"),
                List.of("Item A"),
                List.of(
                        new ProfileRecipeSummary(
                                "recipe-1", "Recipe A")
                )
        );
    }

    private void assertEmptyState(ProfileState state) {
        assertEquals("", state.getUsername());
        assertTrue(state.getFavouriteNames().isEmpty());
        assertTrue(state.getCustomRecipes().isEmpty());
        assertEquals("", state.getErrorMessage());
        assertFalse(state.isProfileSuccessful());
    }
}
