package com.formos.vendor;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class RecipeCalculator {

    private static final double BLENDED_FRUIT_RATIO = 0.50;
    private static final double ICE_RATIO = 0.30;
    private static final double CONDENSED_MILK_RATIO = 0.20;
    private static final double SUGAR_PER_100ML = 8.0;

    public Map<Ingredient, Double> calculateIngredients(DrinkOrder order) {
        Map<Ingredient, Double> required = new EnumMap<>(Ingredient.class);
        int totalMl = order.getSize().getTotalMl();
        List<Flavor> flavors = order.getFlavors();
        int numFlavors = flavors.size();

        double blendedFruitTotal = totalMl * BLENDED_FRUIT_RATIO;
        double blendedFruitPerFlavor = blendedFruitTotal / numFlavors;

        for (Flavor flavor : flavors) {
            double fruitGrams = (blendedFruitPerFlavor / 100.0) * flavor.getGramsPerHundredMlBlended();
            Ingredient ing = flavor.getFruitIngredient();
            required.merge(ing, fruitGrams, Double::sum);
        }

        required.put(Ingredient.ICE, totalMl * ICE_RATIO);
        required.put(Ingredient.CONDENSED_MILK, totalMl * CONDENSED_MILK_RATIO);
        required.put(Ingredient.SUGAR, (totalMl / 100.0) * SUGAR_PER_100ML);

        return required;
    }

    public double calculateCost(Map<Ingredient, Double> ingredients, Inventory inventory) {
        double cost = 0.0;
        for (Map.Entry<Ingredient, Double> entry : ingredients.entrySet()) {
            cost += entry.getValue() * inventory.getCostPerUnit(entry.getKey());
        }
        return cost;
    }

    public double calculateMinIngredientsForDrinks(DrinkOrder order, int numDrinks) {
        return numDrinks;
    }
}
