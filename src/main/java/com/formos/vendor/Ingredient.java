package com.formos.vendor;

public enum Ingredient {
    STRAWBERRIES("Strawberries", "g"),
    BANANAS("Bananas", "g"),
    MANGO("Mango", "g"),
    ICE("Ice", "ml"),
    CONDENSED_MILK("Condensed Milk", "ml"),
    SUGAR("Sugar", "g");

    private final String displayName;
    private final String unit;

    Ingredient(String displayName, String unit) {
        this.displayName = displayName;
        this.unit = unit;
    }

    public String getDisplayName() { return displayName; }
    public String getUnit() { return unit; }
}
