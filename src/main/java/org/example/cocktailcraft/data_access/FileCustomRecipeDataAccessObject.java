package org.example.cocktailcraft.data_access;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.use_case.customize.CustomizeDataAccessInterface;
import org.example.cocktailcraft.use_case.profile.ProfileRecipeDataAccessInterface;
import org.example.cocktailcraft.use_case.view_custom_recipe.ViewCustomRecipeDataAccessInterface;

public class FileCustomRecipeDataAccessObject
        implements CustomizeDataAccessInterface,
        ProfileRecipeDataAccessInterface,
        ViewCustomRecipeDataAccessInterface {

    private final Path filePath;
    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public FileCustomRecipeDataAccessObject(Path filePath) {
        this.filePath = filePath.toAbsolutePath();
    }

    @Override
    public Optional<CustomRecipe> findById(String customRecipeId)
            throws IOException {

        for (CustomRecipe recipe : readRecipes()) {
            if (recipe.getId().equals(customRecipeId)) {
                return Optional.of(recipe);
            }
        }

        return Optional.empty();
    }

    @Override
    public void save(CustomRecipe recipe) throws IOException {
        List<CustomRecipe> recipes = readRecipes();

        recipes.removeIf(existing ->
                existing.getId().equals(recipe.getId()));

        recipes.add(recipe);

        writeRecipes(recipes);
    }

    @Override
    public List<CustomRecipe> findByOwnerId(String ownerId)
            throws IOException {

        final List<CustomRecipe> ownedRecipes = new ArrayList<>();

        for (CustomRecipe recipe : readRecipes()) {
            if (recipe.getOwnerId().equals(ownerId)) {
                ownedRecipes.add(recipe);
            }
        }

        return List.copyOf(ownedRecipes);
    }

    private List<CustomRecipe> readRecipes() throws IOException {
        final List<CustomRecipe> recipes = new ArrayList<>();

        if (Files.notExists(filePath)) {
            return recipes;
        }

        try (Reader reader =
                     Files.newBufferedReader(filePath, StandardCharsets.UTF_8)) {

            // Parse into a JSON tree and build each recipe through its constructor.
            // Letting Gson instantiate CustomRecipe directly would write its final
            // fields by reflection, which JDK 26+ warns about (JEP 500).
            final JsonElement root = JsonParser.parseReader(reader);

            if (root == null || !root.isJsonArray()) {
                throw new IOException("Custom recipe file is empty or invalid.");
            }

            for (JsonElement element : root.getAsJsonArray()) {
                recipes.add(readRecipe(element));
            }

            return recipes;
        } catch (JsonParseException | IllegalStateException exception) {
            throw new IOException(
                    "Unable to read custom recipe data.",
                    exception
            );
        }
    }

    private static CustomRecipe readRecipe(JsonElement element)
            throws IOException {

        if (element == null || !element.isJsonObject()) {
            throw invalidRecipe();
        }

        final JsonObject fields = element.getAsJsonObject();
        final String id = requiredString(fields, "id");
        final String ownerId = requiredString(fields, "ownerId");
        final String originalCocktailId =
                requiredString(fields, "originalCocktailId");
        final String name = requiredString(fields, "name");
        final String instructions = optionalString(fields, "instructions");

        final JsonElement storedIngredients = fields.get("ingredients");
        if (storedIngredients == null || !storedIngredients.isJsonArray()) {
            throw invalidRecipe();
        }

        final List<RecipeIngredient> ingredients = new ArrayList<>();
        for (JsonElement item : storedIngredients.getAsJsonArray()) {
            if (!item.isJsonObject()) {
                throw invalidRecipe();
            }
            final JsonObject ingredient = item.getAsJsonObject();
            ingredients.add(new RecipeIngredient(
                    optionalString(ingredient, "ingredient"),
                    optionalString(ingredient, "amount"),
                    optionalString(ingredient, "unit")
            ));
        }

        return new CustomRecipe(id, ownerId, originalCocktailId, name,
                ingredients, instructions);
    }

    private static String requiredString(JsonObject fields, String key)
            throws IOException {

        final String value = optionalString(fields, key);
        if (value == null) {
            throw invalidRecipe();
        }
        return value;
    }

    private static String optionalString(JsonObject fields, String key)
            throws IOException {

        final JsonElement value = fields.get(key);
        if (value == null || value.isJsonNull()) {
            return null;
        }
        if (!value.isJsonPrimitive()) {
            throw invalidRecipe();
        }
        return value.getAsString();
    }

    private static IOException invalidRecipe() {
        return new IOException("Invalid custom recipe data.");
    }

    private void writeRecipes(List<CustomRecipe> recipes) throws IOException {
        Path directory = filePath.getParent();
        Files.createDirectories(directory);

        Path temporaryFile =
                Files.createTempFile(directory, "custom-recipes-", ".tmp");

        try {
            Files.writeString(
                    temporaryFile,
                    gson.toJson(recipes),
                    StandardCharsets.UTF_8
            );

            try {
                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporaryFile,
                        filePath,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }
}
