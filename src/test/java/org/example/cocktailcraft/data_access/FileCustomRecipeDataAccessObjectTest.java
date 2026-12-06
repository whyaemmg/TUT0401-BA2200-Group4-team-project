package org.example.cocktailcraft.data_access;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.example.cocktailcraft.entity.CustomRecipe;
import org.example.cocktailcraft.entity.RecipeIngredient;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FileCustomRecipeDataAccessObjectTest {
    @TempDir
    Path directory;

    @Test
    void roundTripsEveryFieldThroughTheFile() throws IOException {
        final Path file = directory.resolve("custom-recipes.json");
        final CustomRecipe saved = new CustomRecipe("recipe-1", "user-1", "mojito", "My Mojito",
                List.of(new RecipeIngredient("White Rum", "45", "ml"),
                        new RecipeIngredient("Lime", "1", "wedge")),
                "Muddle, then stir.");
        new FileCustomRecipeDataAccessObject(file).save(saved);

        final CustomRecipe loaded = new FileCustomRecipeDataAccessObject(file)
                .findById("recipe-1").orElseThrow();
        assertEquals("user-1", loaded.getOwnerId());
        assertEquals("mojito", loaded.getOriginalCocktailId());
        assertEquals("My Mojito", loaded.getName());
        assertEquals("Muddle, then stir.", loaded.getInstructions());
        assertEquals(2, loaded.getIngredients().size());
        assertEquals("Lime", loaded.getIngredients().get(1).getName());
        assertEquals("1", loaded.getIngredients().get(1).getAmount());
        assertEquals("wedge", loaded.getIngredients().get(1).getUnit());
    }

    @Test
    void treatsNullInstructionsAsEmpty() throws IOException {
        final Path file = directory.resolve("custom-recipes.json");
        Files.writeString(file, "[{\"id\":\"r\",\"ownerId\":\"u\",\"originalCocktailId\":\"c\","
                + "\"name\":\"n\",\"ingredients\":[],\"instructions\":null}]");
        assertEquals("", new FileCustomRecipeDataAccessObject(file)
                .findById("r").orElseThrow().getInstructions());
    }

    @Test
    void rejectsRecipesWithMissingRequiredFields() throws IOException {
        final Path file = directory.resolve("custom-recipes.json");
        Files.writeString(file, "[{\"id\":\"r\",\"originalCocktailId\":\"c\","
                + "\"name\":\"n\",\"ingredients\":[]}]");
        final FileCustomRecipeDataAccessObject dataAccess = new FileCustomRecipeDataAccessObject(file);
        assertThrows(IOException.class, () -> dataAccess.findById("r"));
    }

    @Test
    void rejectsMalformedFiles() throws IOException {
        final Path file = directory.resolve("custom-recipes.json");
        for (String content : List.of("", "{}", "[1]", "[{\"id\":\"r\"", "[{\"id\":\"r\",\"ownerId\":\"u\","
                + "\"originalCocktailId\":\"c\",\"name\":\"n\",\"ingredients\":{}}]")) {
            Files.writeString(file, content);
            final FileCustomRecipeDataAccessObject dataAccess = new FileCustomRecipeDataAccessObject(file);
            assertThrows(IOException.class, () -> dataAccess.findByOwnerId("u"), content);
        }
        assertTrue(Files.exists(file));
    }
}
