package com.formos.vendor;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SalesReport {

    private final List<SaleRecord> records;

    public SalesReport(List<SaleRecord> records) {
        this.records = new ArrayList<>(records);
    }

    public void print() {
        if (records.isEmpty()) {
            System.out.println("  No sales recorded yet.");
            return;
        }

        Map<LocalDate, List<SaleRecord>> byDay = new LinkedHashMap<>();
        for (SaleRecord r : records) {
            byDay.computeIfAbsent(r.getDate(), k -> new ArrayList<>()).add(r);
        }

        double grandTotal = 0;
        int grandCount = 0;

        for (Map.Entry<LocalDate, List<SaleRecord>> entry : byDay.entrySet()) {
            LocalDate date = entry.getKey();
            List<SaleRecord> daySales = entry.getValue();
            double dayTotal = daySales.stream().mapToDouble(SaleRecord::getPrice).sum();
            grandTotal += dayTotal;
            grandCount += daySales.size();

            System.out.printf("  Date: %s | Sales: %d | Revenue: $%.2f%n",
                    date, daySales.size(), dayTotal);

            for (SaleRecord sale : daySales) {
                System.out.printf("    - %s  $%.2f%n",
                        sale.getOrder().getDescription(), sale.getPrice());
            }
        }

        System.out.println("  ----------------------------------------");
        System.out.printf("  TOTAL SALES: %d drinks | TOTAL REVENUE: $%.2f%n", grandCount, grandTotal);
    }
}
