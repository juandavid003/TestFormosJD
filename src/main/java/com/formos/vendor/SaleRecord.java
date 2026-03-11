package com.formos.vendor;

import java.time.LocalDate;

public class SaleRecord {
    private final LocalDate date;
    private final DrinkOrder order;
    private final double price;

    public SaleRecord(DrinkOrder order, double price) {
        this.date = LocalDate.now();
        this.order = order;
        this.price = price;
    }

    public LocalDate getDate() { return date; }
    public DrinkOrder getOrder() { return order; }
    public double getPrice() { return price; }
}
