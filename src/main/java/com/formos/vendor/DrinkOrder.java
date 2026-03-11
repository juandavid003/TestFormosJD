package com.formos.vendor;

import java.util.List;
import java.util.ArrayList;

public class DrinkOrder {
    private final List<Flavor> flavors;
    private final DrinkSize size;

    public DrinkOrder(DrinkSize size, Flavor... flavors) {
        this.size = size;
        this.flavors = new ArrayList<>();
        for (Flavor f : flavors) {
            this.flavors.add(f);
        }
    }

    public List<Flavor> getFlavors() { return flavors; }
    public DrinkSize getSize() { return size; }

    public String getDescription() {
        StringBuilder sb = new StringBuilder();
        sb.append(size.getDisplayName()).append(" (").append(size.getTotalMl()).append("ml) ");
        for (int i = 0; i < flavors.size(); i++) {
            if (i > 0) sb.append(" & ");
            sb.append(flavors.get(i).getDisplayName());
        }
        sb.append(" Drink");
        return sb.toString();
    }
}
