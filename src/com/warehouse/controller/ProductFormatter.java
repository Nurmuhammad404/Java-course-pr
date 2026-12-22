package com.warehouse.controller;

import com.warehouse.entity.Product;
import com.warehouse.service.InventorySummary;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Turns products and summaries into text for the user (serialization of the results).
 */
final class ProductFormatter {

    private static final TextTable PRODUCT_TABLE = new TextTable(
            new String[]{"ID", "Category", "Name", "Brand", "Type", "Color", "Gender", "Size", "Price", "Qty", "Total"},
            new boolean[]{false, false, false, false, false, false, false, false, true, true, true});

    private static final TextTable SUMMARY_TABLE = new TextTable(
            new String[]{"Category", "Products", "Units", "Value"},
            new boolean[]{false, true, true, true});

    private ProductFormatter() {
    }

    /**
     * @param products the products to show
     * @return a table with one row per product and a line with the totals,
     * or a "not found" message if the list is empty
     */
    static String formatProducts(List<Product> products) {
        if (products.isEmpty()) {
            return "No products found.";
        }
        List<String[]> rows = new ArrayList<>();
        int units = 0;
        double value = 0;
        for (Product product : products) {
            rows.add(new String[]{
                    product.getId(),
                    product.getCategory().getLabel(),
                    product.getName(),
                    product.getBrand(),
                    product.getType(),
                    product.getColor(),
                    product.getGender().getLabel(),
                    product.getSizeLabel(),
                    money(product.getPrice()),
                    String.valueOf(product.getQuantity()),
                    money(product.getTotalValue())});
            units += product.getQuantity();
            value += product.getTotalValue();
        }
        return PRODUCT_TABLE.render(rows)
                + "Found " + products.size() + " product(s), " + units + " item(s) in stock, total value "
                + money(value);
    }

    /**
     * @param summary the inventory totals
     * @return a table with one row per category and a total row
     */
    static String formatSummary(InventorySummary summary) {
        List<String[]> rows = new ArrayList<>();
        summary.byCategory().entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .forEach(entry -> rows.add(new String[]{
                        entry.getKey().getLabel(),
                        String.valueOf(entry.getValue().products()),
                        String.valueOf(entry.getValue().units()),
                        money(entry.getValue().value())}));
        rows.add(new String[]{
                "Total",
                String.valueOf(summary.totalProducts()),
                String.valueOf(summary.totalUnits()),
                money(summary.totalValue())});
        return SUMMARY_TABLE.render(rows).stripTrailing();
    }

    /**
     * @param amount an amount of money
     * @return the amount with two decimals and a dot, e.g. {@code 89.90}
     */
    static String money(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }
}
