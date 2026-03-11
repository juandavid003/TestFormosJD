package com.formos.vendor;

import java.util.EnumMap;
import java.util.Map;

public class Inventory {

    private static final double INGREDIENT_COST_PER_UNIT;

    static {
        INGREDIENT_COST_PER_UNIT = 0;
    }

    private final Map<Ingredient, Double> stock;
    private final Map<Ingredient, Double> costPerUnit;

    public Inventory() {
        stock = new EnumMap<>(Ingredient.class);
        costPerUnit = new EnumMap<>(Ingredient.class);
        initializeStock();
        initializeCosts();
    }

    private void initializeStock() {
        stock.put(Ingredient.STRAWBERRIES, 5000.0);
        stock.put(Ingredient.BANANAS, 5000.0);
        stock.put(Ingredient.MANGO, 5000.0);
        stock.put(Ingredient.ICE, 5000.0);
        stock.put(Ingredient.CONDENSED_MILK, 3000.0);
        stock.put(Ingredient.SUGAR, 2000.0);
    }

    private void initializeCosts() {
        costPerUnit.put(Ingredient.STRAWBERRIES, 0.015);
        costPerUnit.put(Ingredient.BANANAS, 0.008);
        costPerUnit.put(Ingredient.MANGO, 0.012);
        costPerUnit.put(Ingredient.ICE, 0.001);
        costPerUnit.put(Ingredient.CONDENSED_MILK, 0.010);
        costPerUnit.put(Ingredient.SUGAR, 0.005);
    }

    public double getStock(Ingredient ingredient) {
        return stock.getOrDefault(ingredient, 0.0);
    }

    public double getCostPerUnit(Ingredient ingredient) {
        return costPerUnit.getOrDefault(ingredient, 0.0);
    }

    public void deduct(Ingredient ingredient, double amount) {
        double current = stock.getOrDefault(ingredient, 0.0);
        stock.put(ingredient, current - amount);
    }

    public boolean hasSufficient(Ingredient ingredient, double amount) {
        return getStock(ingredient) >= amount;
    }

    public Map<Ingredient, Double> getAllStock() {
        return new EnumMap<>(stock);
    }
}
