package org.example.cocktailcraft.use_case.view_custom_recipe;

import java.io.IOException;
import java.util.Optional;

import org.example.cocktailcraft.entity.CustomRecipe;

public interface ViewCustomRecipeDataAccessInterface {

    Optional<CustomRecipe> findById(String recipeId)
            throws IOException;
}
