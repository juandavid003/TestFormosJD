package com.formos.vendor;

public enum Flavor {
    STRAWBERRY("Strawberry", Ingredient.STRAWBERRIES, 100.0),
    BANANA("Banana", Ingredient.BANANAS, 120.0),
    MANGO("Mango", Ingredient.MANGO, 140.0);

    private final String displayName;
    private final Ingredient fruitIngredient;
    private final double gramsPerHundredMlBlended;

    Flavor(String displayName, Ingredient fruitIngredient, double gramsPerHundredMlBlended) {
        this.displayName = displayName;
        this.fruitIngredient = fruitIngredient;
        this.gramsPerHundredMlBlended = gramsPerHundredMlBlended;
    }

    public String getDisplayName() { return displayName; }
    public Ingredient getFruitIngredient() { return fruitIngredient; }
    public double getGramsPerHundredMlBlended() { return gramsPerHundredMlBlended; }
}
