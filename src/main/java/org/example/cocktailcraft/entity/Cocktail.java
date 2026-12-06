package org.example.cocktailcraft.entity;

import java.util.List;

public class Cocktail {
    private final String id;
    private final String name;
    private final List<RecipeIngredient> ingredients;
    private final Tags tags;
    private final String instructions;
    private final Double abv;
    private final String glass;

    public Cocktail(String id, String name,
                    List<RecipeIngredient> ingredients, Tags tags) {
        this(id, name, ingredients, tags, "");
    }

    public Cocktail(String id, String name,
                    List<RecipeIngredient> ingredients, Tags tags, String instructions) {
        this(id, name, ingredients, tags, instructions, null);
    }

    public Cocktail(String id, String name, List<RecipeIngredient> ingredients,
                    Tags tags, String instructions, Double abv) {
        this(id, name, ingredients, tags, instructions, abv, null);
    }

    public Cocktail(String id, String name, List<RecipeIngredient> ingredients,
                    Tags tags, String instructions, Double abv, String glass) {
        Tags.AlcoholRange.fromAbv(abv);
        this.glass = glass == null || glass.isBlank() ? null : glass;
        this.abv = abv;
        this.id = id;
        this.name = name;
        this.ingredients = List.copyOf(ingredients);
        this.tags = tags;
        this.instructions = instructions == null ? "" : instructions;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public List<RecipeIngredient> getIngredients() {
        return ingredients;
    }

    public Tags getTags() {
        return tags;
    }

    public String getInstructions() {
        return instructions;
    }

    /** Returns the source recipe ABV percentage, or null when not supplied. */
    public Double getAbv() {
        return abv;
    }

    /** Returns the serving glass named by the source recipe, or null when not supplied. */
    public String getGlass() {
        return glass;
    }

    public Tags.AlcoholRange getAlcoholRange() {
        return Tags.AlcoholRange.fromAbv(abv);
    }

}
