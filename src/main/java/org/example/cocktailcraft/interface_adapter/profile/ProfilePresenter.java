package org.example.cocktailcraft.interface_adapter.profile;

import org.example.cocktailcraft.use_case.profile.ProfileOutputBoundary;
import org.example.cocktailcraft.use_case.profile.ProfileOutputData;

public class ProfilePresenter implements ProfileOutputBoundary {

    private final ProfileViewModel profileViewModel;

    public ProfilePresenter(ProfileViewModel profileViewModel) {
        this.profileViewModel = profileViewModel;
    }

    @Override
    public void prepareSuccessView(ProfileOutputData outputData) {
        final ProfileState state = new ProfileState();

        state.setUsername(outputData.getUsername());
        state.setFavouriteNames(outputData.getFavouriteNames());
        state.setFavouriteIds(outputData.getFavouriteIds());
        state.setCustomRecipes(outputData.getCustomRecipes());
        state.setProfileSuccessful(true);

        profileViewModel.setState(state);
        profileViewModel.notifyStateChanged();
    }

    @Override
    public void prepareFailView(String errorMessage) {
        final ProfileState state = new ProfileState();

        state.setErrorMessage(errorMessage);
        state.setProfileSuccessful(false);

        profileViewModel.setState(state);
        profileViewModel.notifyStateChanged();
    }
}
