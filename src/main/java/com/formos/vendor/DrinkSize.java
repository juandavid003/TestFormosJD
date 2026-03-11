package com.formos.vendor;

public enum DrinkSize {
    SMALL("Small", 200),
    MEDIUM("Medium", 300),
    LARGE("Large", 400);

    private final String displayName;
    private final int totalMl;

    DrinkSize(String displayName, int totalMl) {
        this.displayName = displayName;
        this.totalMl = totalMl;
    }

    public String getDisplayName() { return displayName; }
    public int getTotalMl() { return totalMl; }
}
