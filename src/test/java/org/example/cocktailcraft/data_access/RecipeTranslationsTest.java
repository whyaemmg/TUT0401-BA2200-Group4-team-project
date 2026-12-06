package org.example.cocktailcraft.data_access;

import java.io.IOException;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.entity.Tags;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RecipeTranslationsTest {
    @Test
    void translatesCranberryOuncesAsWeight() throws Exception {
        Cocktail source = new CocktailJsonReader()
                .read("/bar-assistant/data/cocktails/spiced-cranberry-orange-punch/data.json");
        Cocktail chinese = new RecipeTranslations("zh").translate(source);
        Cocktail french = new RecipeTranslations("fr").translate(source);

        assertTrue(chinese.getIngredients().stream().anyMatch(ingredient ->
                "蔓越莓".equals(ingredient.getName()) && "12".equals(ingredient.getAmount())
                        && "盎司".equals(ingredient.getUnit())));
        assertTrue(french.getIngredients().stream().anyMatch(ingredient ->
                "canneberges".equals(ingredient.getName()) && "12".equals(ingredient.getAmount())
                        && "oz".equals(ingredient.getUnit())));
    }

    @Test
    void translatesTheCatalogRecipeWithoutChangingItsIdentityOrQuantities() throws Exception {
        Cocktail source = new CocktailJsonReader().read("/bar-assistant/data/cocktails/andalusian-buck/data.json");
        Cocktail chinese = new RecipeTranslations("zh").translate(source);
        Cocktail french = new RecipeTranslations("fr").translate(source);

        assertEquals(source.getId(), chinese.getId());
        assertEquals(source.getIngredients().get(0).getAmount(), chinese.getIngredients().get(0).getAmount());
        assertEquals("安达卢西亚巴克", chinese.getName());
        assertEquals("金酒", chinese.getIngredients().get(0).getName());
        assertEquals("毫升", chinese.getIngredients().get(0).getUnit());
        assertTrue(chinese.getInstructions().contains("摇匀至充分冷却"));
        assertEquals("Buck andalou", french.getName());
        assertTrue(french.getInstructions().contains("Secouez"));
        assertEquals("Andalusian Buck", source.getName());
        assertEquals(source, new RecipeTranslations("en").translate(source));
    }

    @ParameterizedTest
    @CsvSource({
        "en, Lemon, Strawberry",
        "fr, Citron, Fraises",
        "zh, 柠檬, 草莓"
    })
    void preservesBundledIngredientIdsAcrossLanguages(String language, String lemonName, String strawberryName)
            throws IOException {
        final RecipeTranslations translations = new RecipeTranslations(language);
        final Cocktail recipe = new CocktailJsonReader(translations::translate)
                .read("/bar-assistant/data/cocktails/pimms-cup/data.json");
        final List<RecipeIngredient> ingredients = recipe.getIngredients();

        assertEquals(List.of("pimms-1", "lemon-soda", "cucumber", "lemon", "strawberry"),
                ingredients.stream().map(RecipeIngredient::getCatalogId).collect(Collectors.toList()));
        assertEquals(lemonName, ingredients.get(3).getName());
        assertEquals(strawberryName, ingredients.get(4).getName());
    }

    @Test
    void translatesAnIngredientWithoutAssigningItACatalogId() {
        final RecipeIngredient ingredient = new RecipeIngredient("Mint", "2", "whole");
        final Cocktail recipe = new Cocktail("sample", "Sample", List.of(ingredient), new Tags(Set.of()));

        final RecipeIngredient translated = new RecipeTranslations("fr").translate(recipe).getIngredients().get(0);

        assertNull(ingredient.getCatalogId());
        assertNull(translated.getCatalogId());
        assertEquals("Menthe", translated.getName());
        assertEquals(ingredient.getAmount(), translated.getAmount());
    }
}
