package org.example.cocktailcraft.data_access;

import org.example.cocktailcraft.use_case.favourite.FavouriteDataAccessInterface;
import org.example.cocktailcraft.use_case.login.LoginDataAccessInterface;
import org.example.cocktailcraft.use_case.profile.ProfileDataAccessInterface;
import org.example.cocktailcraft.use_case.signup.SignupDataAccessInterface;

public interface UserDataAccess extends SignupDataAccessInterface, LoginDataAccessInterface,
        FavouriteDataAccessInterface, ProfileDataAccessInterface {
}
