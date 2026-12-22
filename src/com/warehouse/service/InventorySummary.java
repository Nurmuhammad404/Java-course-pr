package com.warehouse.service;

import com.warehouse.entity.Category;

import java.util.Map;

/**
 * Totals of the whole inventory and of every category.
 *
 * @param byCategory numbers per category; contains every category, even an empty one
 */
public record InventorySummary(Map<Category, CategoryStats> byCategory) {

    /**
     * Totals of one category.
     *
     * @param products number of different products
     * @param units    number of items in stock
     * @param value    value of all items in stock (price * quantity)
     */
    public record CategoryStats(int products, int units, double value) {
    }

    public InventorySummary {
        byCategory = Map.copyOf(byCategory);
    }

    /**
     * @return number of different products in all categories
     */
    public int totalProducts() {
        return byCategory.values().stream().mapToInt(CategoryStats::products).sum();
    }

    /**
     * @return number of items in stock in all categories
     */
    public int totalUnits() {
        return byCategory.values().stream().mapToInt(CategoryStats::units).sum();
    }

    /**
     * @return value of all items in stock in all categories
     */
    public double totalValue() {
        return byCategory.values().stream().mapToDouble(CategoryStats::value).sum();
    }
}
