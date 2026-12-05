package org.example.cocktailcraft.interface_adapter.profile;

import java.util.List;

import org.example.cocktailcraft.use_case.profile.ProfileRecipeSummary;

public class ProfileState {

    private String username = "";
    private List<String> favouriteNames = List.of();
    private List<ProfileRecipeSummary> customRecipes = List.of();
    private String errorMessage = "";
    private boolean profileSuccessful;
    private List<String> favouriteIds = List.of();

    public List<String> getFavouriteIds() {
        return favouriteIds;
    }

    public void setFavouriteIds(List<String> favouriteIds) {
        this.favouriteIds = List.copyOf(favouriteIds);
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public List<String> getFavouriteNames() {
        return favouriteNames;
    }

    public void setFavouriteNames(List<String> favouriteNames) {
        this.favouriteNames = List.copyOf(favouriteNames);
    }

    public List<ProfileRecipeSummary> getCustomRecipes() {
        return customRecipes;
    }

    public void setCustomRecipes(
            List<ProfileRecipeSummary> customRecipes) {
        this.customRecipes = List.copyOf(customRecipes);
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public boolean isProfileSuccessful() {
        return profileSuccessful;
    }

    public void setProfileSuccessful(boolean profileSuccessful) {
        this.profileSuccessful = profileSuccessful;
    }
}
