package org.example.cocktailcraft.data_access;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonParseException;
import org.example.cocktailcraft.entity.Cocktail;
import org.example.cocktailcraft.entity.RecipeIngredient;
import org.example.cocktailcraft.use_case.click.ClickDataAccessInterface;
import org.example.cocktailcraft.entity.Tags;
import org.example.cocktailcraft.entity.Tags.BaseSpirit;
import org.example.cocktailcraft.use_case.profile.ProfileCatalogDataAccessInterface;

import java.io.IOException;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.HashMap;
import java.util.Map;
import java.util.EnumSet;
import java.util.Set;
import java.util.function.UnaryOperator;
import java.util.Locale;

public class CocktailJsonReader
        implements ClickDataAccessInterface,
        ProfileCatalogDataAccessInterface {
    public static final String DATASET_INDEX = "/bar-assistant/cocktail-index.txt";
    private final Map<String, String> ingredientParents = new HashMap<>();
    private final UnaryOperator<Cocktail> translate;

    public CocktailJsonReader() {
        this(UnaryOperator.identity());
    }

    public CocktailJsonReader(UnaryOperator<Cocktail> translate) {
        this.translate = translate;
    }

    /** Reads the bundled dataset once per call; callers should retain the result. */
    public List<Cocktail> readAll() throws IOException {
        return readAll(DATASET_INDEX);
    }

    public List<Cocktail> readAll(String indexPath) throws IOException {
        List<Cocktail> cocktails = new ArrayList<>();
        Set<String> seenPaths = new HashSet<>();
        try (BufferedReader index = new BufferedReader(openResource(indexPath))) {
            String line;
            int lineNumber = 0;
            while ((line = index.readLine()) != null) {
                lineNumber++;
                String path = line.trim();
                if (path.isEmpty()) {
                    continue;
                }
                if (!path.startsWith("/") || !seenPaths.add(path)) {
                    throw new IOException("Invalid or duplicate resource path in "
                            + indexPath + " at line " + lineNumber + ": " + path);
                }
                cocktails.add(read(path));
            }
        }
        if (cocktails.isEmpty()) {
            throw new IOException("Dataset index is empty: " + indexPath);
        }
        return List.copyOf(cocktails);
    }

    public Cocktail read(String resourcePath) throws IOException {
        try (Reader reader = openResource(resourcePath)) {
            JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
            String id = json.get("_id").getAsString();
            String name = json.get("name").getAsString();
            JsonElement instructionsValue = json.get("instructions");
            String instructions = instructionsValue == null || instructionsValue.isJsonNull()
                    ? "" : instructionsValue.getAsString();
            List<RecipeIngredient> ingredients = new ArrayList<>();
            Set<BaseSpirit> baseSpirits = EnumSet.noneOf(BaseSpirit.class);

            for (JsonElement element : json.getAsJsonArray("ingredients")) {
                JsonObject ingredient = element.getAsJsonObject();
                String catalogId = ingredient.get("_id").getAsString();
                baseSpirits.addAll(readBaseSpirits(catalogId));

                ingredients.add(new RecipeIngredient(
                        ingredient.get("name").getAsString(),
                        ingredient.get("amount").getAsString(),
                        ingredient.get("units").getAsString(),
                        catalogId
                ));
            }

            return translate.apply(new Cocktail(id, name, ingredients,
                    new Tags(baseSpirits, readFlavors(json)), instructions, readAbv(json), readGlass(json)));
        } catch (JsonParseException | IllegalStateException | NullPointerException
                 | UnsupportedOperationException exception) {
            throw new IOException("Invalid cocktail JSON: " + resourcePath, exception);
        }
    }

    private static String readGlass(JsonObject json) {
        JsonElement value = json.get("glass");
        if (value == null || value.isJsonNull() || !value.isJsonPrimitive()) {
            return null;
        }
        return value.getAsString();
    }

    private Double readAbv(JsonObject json) throws IOException {
        JsonElement value = json.get("abv");
        if (value == null || value.isJsonNull()) {
            return null;
        }
        if (!value.isJsonPrimitive() || !value.getAsJsonPrimitive().isNumber()) {
            throw new IOException("Invalid recipe ABV: expected a number.");
        }
        double abv = value.getAsDouble();
        if (!Double.isFinite(abv) || abv < 0 || abv > 100) {
            throw new IOException("Invalid recipe ABV: expected a percentage between 0 and 100.");
        }
        return abv;
    }

    private Set<Tags.Flavor> readFlavors(JsonObject json) throws IOException {
        Set<Tags.Flavor> flavors = EnumSet.noneOf(Tags.Flavor.class);
        JsonElement tags = json.get("tags");
        if (tags == null || tags.isJsonNull()) {
            return flavors;
        }
        for (JsonElement tag : tags.getAsJsonArray()) {
            if (!tag.isJsonPrimitive() || !tag.getAsJsonPrimitive().isString()) {
                throw new IOException("Invalid recipe flavor tag: expected a string.");
            }
            switch (tag.getAsString().strip().toLowerCase(Locale.ROOT)) {
                case "sweet":
                case "dessert":
                    flavors.add(Tags.Flavor.SWEET);
                    break;
                case "sour":
                case "citrusy":
                    flavors.add(Tags.Flavor.SOUR_CITRUS);
                    break;
                case "fruity":
                case "tropical":
                    flavors.add(Tags.Flavor.FRUITY_TROPICAL);
                    break;
                case "bitter":
                    flavors.add(Tags.Flavor.BITTER);
                    break;
                case "herbal":
                case "herbacious":
                case "herbaceous":
                case "floral":
                case "minty":
                    flavors.add(Tags.Flavor.HERBAL_FLORAL);
                    break;
                case "smokey":
                case "smoky":
                case "spicy":
                    flavors.add(Tags.Flavor.SMOKY_SPICY);
                    break;
                case "coffee":
                case "nutty":
                    flavors.add(Tags.Flavor.COFFEE_NUTTY);
                    break;
                case "savory":
                case "savoury":
                case "briny":
                    flavors.add(Tags.Flavor.SAVORY);
                    break;
                case "dry":
                    flavors.add(Tags.Flavor.DRY);
                    break;
                default:
                    // Source tags also include seasons, recipe families and IBA categories.
                    break;
            }
        }
        return flavors;
    }

    private Set<BaseSpirit> readBaseSpirits(String ingredientId) throws IOException {
        Set<String> visited = new HashSet<>();
        String currentId = ingredientId;
        while (currentId != null) {
            if (!visited.add(currentId)) {
                throw new IOException("Ingredient parent cycle: " + ingredientId);
            }
            switch (currentId) {
                case "gin":
                    return Set.of(BaseSpirit.GIN);
                case "vodka":
                    return Set.of(BaseSpirit.VODKA);
                case "rum":
                    return Set.of(BaseSpirit.RUM);
                case "tequila":
                    return Set.of(BaseSpirit.TEQUILA);
                case "whiskey":
                    return Set.of(BaseSpirit.WHISKEY);
                case "brandy":
                    return Set.of(BaseSpirit.BRANDY);
                case "spirits":
                    return Set.of(BaseSpirit.OTHER);
                default:
                    currentId = readParentId(currentId);
            }
        }
        return Set.of();
    }

    private String readParentId(String ingredientId) throws IOException {
        if (!ingredientParents.containsKey(ingredientId)) {
            String path = "/bar-assistant/data/ingredients/" + ingredientId + "/data.json";
            try (Reader reader = openResource(path)) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                JsonElement parent = json.get("_parent_id");
                ingredientParents.put(ingredientId, parent.isJsonNull() ? null : parent.getAsString());
            } catch (JsonParseException | IllegalStateException | NullPointerException
                     | UnsupportedOperationException exception) {
                throw new IOException("Invalid ingredient JSON: " + path, exception);
            }
        }
        return ingredientParents.get(ingredientId);
    }

    private Reader openResource(String resourcePath) throws IOException {
        if (resourcePath == null || !resourcePath.startsWith("/")) {
            throw new IOException("Expected an absolute resource path: " + resourcePath);
        }
        InputStream stream = CocktailJsonReader.class.getResourceAsStream(resourcePath);
        if (stream == null) {
            throw new IOException("Resource not found: " + resourcePath);
        }
        return new InputStreamReader(stream, StandardCharsets.UTF_8);
    }

    @Override
    public Cocktail get(String cocktailId) {
        try {
            for (Cocktail cocktail : readAll()) {
                if (cocktail.getId().equals(cocktailId)) {
                    return cocktail;
                }
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to read cocktail dataset", e);
        }

        return null;
    }

    @Override
    public boolean existsByID(String cocktailId) {
        return get(cocktailId) != null;
    }
}
