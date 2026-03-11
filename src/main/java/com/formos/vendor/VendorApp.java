package com.formos.vendor;

import java.util.*;

public class VendorApp {

    private static final int LOW_STOCK_DRINKS_THRESHOLD = 4;

    private final Inventory inventory;
    private final RecipeCalculator calculator;
    private final PricingService pricingService;
    private final List<SaleRecord> salesRecords;
    private final Scanner scanner;

    public VendorApp() {
        this.inventory = new Inventory();
        this.calculator = new RecipeCalculator();
        this.pricingService = new PricingService();
        this.salesRecords = new ArrayList<>();
        this.scanner = new Scanner(System.in);
    }

    public static void main(String[] args) {
        VendorApp app = new VendorApp();
        app.run();
    }

    public void run() {
        printBanner();
        boolean running = true;
        while (running) {
            printMainMenu();
            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1": showInventory(); break;
                case "2": sellDrink(); break;
                case "3": showSalesReport(); break;
                case "4": running = false; break;
                default:  System.out.println("  Invalid option. Please try again.\n");
            }
        }
        System.out.println("\n  Thank you! Goodbye.\n");
    }

    private void printBanner() {
        System.out.println("╔══════════════════════════════════════════╗");
        System.out.println("║     FRUIT BLEND VENDOR - POS SYSTEM      ║");
        System.out.println("╚══════════════════════════════════════════╝");
        System.out.println();
    }

    private void printMainMenu() {
        System.out.println("  MAIN MENU");
        System.out.println("  ---------");
        System.out.println("  1. View Inventory");
        System.out.println("  2. Sell a Drink");
        System.out.println("  3. Sales Report");
        System.out.println("  4. Exit");
        System.out.print("  Choice: ");
    }

    private void showInventory() {
        System.out.println("\n  CURRENT INVENTORY");
        System.out.println("  -----------------");
        for (Map.Entry<Ingredient, Double> entry : inventory.getAllStock().entrySet()) {
            Ingredient ing = entry.getKey();
            double qty = entry.getValue();
            String warning = isLowStock(ing) ? "  *** LOW STOCK WARNING ***" : "";
            System.out.printf("  %-20s %8.1f %-3s%s%n",
                    ing.getDisplayName(), qty, ing.getUnit(), warning);
        }
        System.out.println();
    }

    private boolean isLowStock(Ingredient ingredient) {
        DrinkOrder sampleMedium = new DrinkOrder(DrinkSize.MEDIUM, Flavor.STRAWBERRY);
        Map<Ingredient, Double> perDrink = calculator.calculateIngredients(sampleMedium);

        double threshold = 0;
        for (Map.Entry<Ingredient, Double> e : perDrink.entrySet()) {
            if (e.getKey() == ingredient) {
                threshold = e.getValue() * LOW_STOCK_DRINKS_THRESHOLD;
                break;
            }
        }

        if (threshold == 0) {
            for (Flavor f : Flavor.values()) {
                DrinkOrder o = new DrinkOrder(DrinkSize.MEDIUM, f);
                Map<Ingredient, Double> r = calculator.calculateIngredients(o);
                if (r.containsKey(ingredient)) {
                    threshold = r.get(ingredient) * LOW_STOCK_DRINKS_THRESHOLD;
                    break;
                }
            }
        }

        return threshold > 0 && inventory.getStock(ingredient) < threshold;
    }

    private void sellDrink() {
        System.out.println("\n  SELL A DRINK");
        System.out.println("  ------------");

        DrinkSize size = chooseDrinkSize();
        if (size == null) return;

        List<Flavor> flavors = chooseFlavors();
        if (flavors == null || flavors.isEmpty()) return;

        DrinkOrder order = new DrinkOrder(size, flavors.toArray(new Flavor[0]));
        Map<Ingredient, Double> required = calculator.calculateIngredients(order);

        if (!canFulfill(required)) {
            System.out.println("\n  SALE DENIED: Insufficient ingredients.");
            printShortage(required);
            System.out.println();
            return;
        }

        double price = pricingService.calculatePrice(order, inventory, calculator);

        System.out.println("\n  Order Summary: " + order.getDescription());
        System.out.printf("  Price: $%.2f%n", price);
        System.out.print("  Confirm sale? (y/n): ");
        String confirm = scanner.nextLine().trim().toLowerCase();
        if (!confirm.equals("y")) {
            System.out.println("  Sale cancelled.\n");
            return;
        }

        for (Map.Entry<Ingredient, Double> entry : required.entrySet()) {
            inventory.deduct(entry.getKey(), entry.getValue());
        }

        salesRecords.add(new SaleRecord(order, price));
        System.out.println("  Sale completed! Enjoy your drink!\n");

        checkAndWarnLowStock();
    }

    private DrinkSize chooseDrinkSize() {
        System.out.println("  Select size:");
        DrinkSize[] sizes = DrinkSize.values();
        for (int i = 0; i < sizes.length; i++) {
            System.out.printf("    %d. %s (%dml)%n", i + 1, sizes[i].getDisplayName(), sizes[i].getTotalMl());
        }
        System.out.print("  Choice: ");
        String input = scanner.nextLine().trim();
        try {
            int idx = Integer.parseInt(input) - 1;
            if (idx >= 0 && idx < sizes.length) return sizes[idx];
        } catch (NumberFormatException ignored) {}
        System.out.println("  Invalid size selection.\n");
        return null;
    }

    private List<Flavor> chooseFlavors() {
        System.out.println("  Select flavor(s) - enter numbers separated by commas for a mix:");
        Flavor[] flavors = Flavor.values();
        for (int i = 0; i < flavors.length; i++) {
            System.out.printf("    %d. %s%n", i + 1, flavors[i].getDisplayName());
        }
        System.out.print("  Choice(s): ");
        String input = scanner.nextLine().trim();
        String[] parts = input.split(",");
        List<Flavor> selected = new ArrayList<>();
        for (String part : parts) {
            try {
                int idx = Integer.parseInt(part.trim()) - 1;
                if (idx >= 0 && idx < flavors.length) {
                    if (!selected.contains(flavors[idx])) {
                        selected.add(flavors[idx]);
                    }
                }
            } catch (NumberFormatException ignored) {}
        }
        if (selected.isEmpty()) {
            System.out.println("  Invalid flavor selection.\n");
            return null;
        }
        return selected;
    }

    private boolean canFulfill(Map<Ingredient, Double> required) {
        for (Map.Entry<Ingredient, Double> entry : required.entrySet()) {
            if (!inventory.hasSufficient(entry.getKey(), entry.getValue())) return false;
        }
        return true;
    }

    private void printShortage(Map<Ingredient, Double> required) {
        for (Map.Entry<Ingredient, Double> entry : required.entrySet()) {
            double have = inventory.getStock(entry.getKey());
            double need = entry.getValue();
            if (have < need) {
                System.out.printf("  - %s: need %.1f%s, have %.1f%s%n",
                        entry.getKey().getDisplayName(),
                        need, entry.getKey().getUnit(),
                        have, entry.getKey().getUnit());
            }
        }
    }

    private void checkAndWarnLowStock() {
        List<String> warnings = new ArrayList<>();
        for (Ingredient ing : Ingredient.values()) {
            if (isLowStock(ing)) {
                warnings.add(ing.getDisplayName());
            }
        }
        if (!warnings.isEmpty()) {
            System.out.println("  *** LOW STOCK WARNING: " + String.join(", ", warnings) + " ***\n");
        }
    }

    private void showSalesReport() {
        System.out.println("\n  DAILY SALES REPORT");
        System.out.println("  ------------------");
        SalesReport report = new SalesReport(salesRecords);
        report.print();
        System.out.println();
    }
}
