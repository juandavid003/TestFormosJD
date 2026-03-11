package com.formos.vendor;

import java.util.Map;

public class PricingService {

    private static final double PROFIT_MARGIN = 0.40;

    public double calculatePrice(DrinkOrder order, Inventory inventory, RecipeCalculator calculator) {
        Map<Ingredient, Double> ingredients = calculator.calculateIngredients(order);
        double cost = calculator.calculateCost(ingredients, inventory);
        double basePrice = cost * (1 + PROFIT_MARGIN);
        return Math.ceil(basePrice * 100) / 100.0;
    }

    public double getMinimumPrice(Flavor flavor, DrinkSize size) {
        switch (size) {
            case SMALL: return 1.50;
            case MEDIUM: return 2.00;
            case LARGE: return 2.75;
            default: return 2.00;
        }
    }
}
