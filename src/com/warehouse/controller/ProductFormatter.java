package com.warehouse.controller;

import com.warehouse.entity.Category;
import com.warehouse.entity.Gender;
import com.warehouse.entity.Product;
import com.warehouse.i18n.Text;
import com.warehouse.service.InventorySummary;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Turns products and summaries into text for the user (serialization of the results).
 */
final class ProductFormatter {

    private static final boolean[] PRODUCT_ALIGNMENT =
            {false, false, false, false, false, false, false, false, true, true, true};
    private static final boolean[] SUMMARY_ALIGNMENT = {false, true, true, true};

    private ProductFormatter() {
    }

    /**
     * @param products the products to show
     * @return a table with one row per product and a line with the totals,
     * or a "not found" message if the list is empty
     */
    static String formatProducts(List<Product> products) {
        if (products.isEmpty()) {
            return Text.NOT_FOUND.get();
        }
        List<String[]> rows = new ArrayList<>();
        int units = 0;
        double value = 0;
        for (Product product : products) {
            rows.add(new String[]{
                    product.getId(),
                    label(product.getCategory()),
                    product.getName(),
                    product.getBrand(),
                    product.getType(),
                    product.getColor(),
                    label(product.getGender()),
                    product.getSizeLabel(),
                    money(product.getPrice()),
                    String.valueOf(product.getQuantity()),
                    money(product.getTotalValue())});
            units += product.getQuantity();
            value += product.getTotalValue();
        }
        String[] headers = headers(Text.ID, Text.CATEGORY, Text.NAME, Text.BRAND, Text.TYPE, Text.COLOR, Text.GENDER,
                Text.SIZE, Text.PRICE, Text.QUANTITY, Text.TOTAL);
        return new TextTable(headers, PRODUCT_ALIGNMENT).render(rows)
                + Text.FOUND.get(products.size(), units, money(value));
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
                        label(entry.getKey()),
                        String.valueOf(entry.getValue().products()),
                        String.valueOf(entry.getValue().units()),
                        money(entry.getValue().value())}));
        rows.add(new String[]{
                Text.TOTAL.get(),
                String.valueOf(summary.totalProducts()),
                String.valueOf(summary.totalUnits()),
                money(summary.totalValue())});
        return new TextTable(headers(Text.CATEGORY, Text.PRODUCT_COUNT, Text.UNITS, Text.VALUE), SUMMARY_ALIGNMENT)
                .render(rows).stripTrailing();
    }

    /**
     * @param amount an amount of money
     * @return the amount with two decimals and a dot, e.g. {@code 89.90}
     */
    static String money(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    private static String[] headers(Text... texts) {
        return Arrays.stream(texts).map(Text::get).toArray(String[]::new);
    }

    private static String label(Category category) {
        return switch (category) {
            case CLOTHING -> Text.CLOTHING.get();
            case FOOTWEAR -> Text.SHOES.get();
        };
    }

    private static String label(Gender gender) {
        return switch (gender) {
            case MEN -> Text.MEN.get();
            case WOMEN -> Text.WOMEN.get();
            case KIDS -> Text.KIDS.get();
            case UNISEX -> Text.UNISEX.get();
        };
    }
}
