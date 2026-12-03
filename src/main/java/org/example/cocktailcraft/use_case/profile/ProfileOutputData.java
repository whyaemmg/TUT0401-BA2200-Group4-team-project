package org.example.cocktailcraft.use_case.profile;

import java.util.List;

public class ProfileOutputData {

    private final String username;
    private final List<String> favouriteNames;
    private final List<ProfileRecipeSummary> customRecipes;

    public ProfileOutputData(String username,
                             List<String> favouriteNames,
                             List<ProfileRecipeSummary> customRecipes) {
        this.username = username;
        this.favouriteNames = List.copyOf(favouriteNames);
        this.customRecipes = List.copyOf(customRecipes);
    }

    public String getUsername() {
        return username;
    }

    public List<String> getFavouriteNames() {
        return favouriteNames;
    }

    public List<ProfileRecipeSummary> getCustomRecipes() {
        return customRecipes;
    }
}
