package org.example.cocktailcraft.use_case.favourite;

import java.io.UncheckedIOException;

import org.example.cocktailcraft.entity.User;

public class FavouriteInteractor implements FavouriteInputBoundary {
    private final FavouriteDataAccessInterface favouriteDataAccessObject;
    private final FavouriteOutputBoundary favouritePresenter;

    public FavouriteInteractor(FavouriteDataAccessInterface favouriteDataAccessObject,
                               FavouriteOutputBoundary favouritePresenter) {
        this.favouriteDataAccessObject = favouriteDataAccessObject;
        this.favouritePresenter = favouritePresenter;
    }

    @Override
    public void execute(FavouriteInputData favouriteInputData) {
        final User user = favouriteInputData.getUser();
        final String cocktailID = favouriteInputData.getCocktailID();
        if (!favouriteDataAccessObject.existsByID(cocktailID)) {
            favouritePresenter.prepareFailView(cocktailID + ": Cocktail does not exist.");
            return;
        }

        final User updated = new User(user.getId(), user.getName(), user.getFavourite());
        updated.favourite(cocktailID);
        try {
            favouriteDataAccessObject.save(updated);
        } catch (UncheckedIOException exception) {
            favouritePresenter.prepareFailView("Unable to save favourites. Please try again.");
            return;
        }

        user.favourite(cocktailID);
        favouritePresenter.prepareSuccessView(new FavouriteOutputData(user.isFavourite(cocktailID)));
    }
}
