package org.example.cocktailcraft.interface_adapter.profile;

import org.example.cocktailcraft.use_case.profile.ProfileInputBoundary;
import org.example.cocktailcraft.use_case.profile.ProfileInputData;

public class ProfileController {

    private final ProfileInputBoundary profileInteractor;

    public ProfileController(ProfileInputBoundary profileInteractor) {
        this.profileInteractor = profileInteractor;
    }

    public void execute(String userId) {
        final ProfileInputData inputData =
                new ProfileInputData(userId);

        profileInteractor.execute(inputData);
    }
}
