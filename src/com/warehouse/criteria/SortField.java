package com.warehouse.criteria;

import com.warehouse.entity.Product;

import java.util.Arrays;
import java.util.Comparator;
import java.util.stream.Collectors;

/**
 * Product properties the list can be sorted by. Every constant knows how to compare two products.
 */
public enum SortField {
    ID("id", Comparator.comparing(Product::getId, String.CASE_INSENSITIVE_ORDER)),
    NAME("name", Comparator.comparing(Product::getName, String.CASE_INSENSITIVE_ORDER)),
    BRAND("brand", Comparator.comparing(Product::getBrand, String.CASE_INSENSITIVE_ORDER)),
    PRICE("price", Comparator.comparingDouble(Product::getPrice)),
    QUANTITY("quantity", Comparator.comparingInt(Product::getQuantity)),
    TOTAL("total", Comparator.comparingDouble(Product::getTotalValue));

    private final String key;
    private final Comparator<Product> comparator;

    SortField(String key, Comparator<Product> comparator) {
        this.key = key;
        this.comparator = comparator;
    }

    /**
     * @return the word the user types to choose this field
     */
    public String getKey() {
        return key;
    }

    /**
     * @return comparator that orders products from the lowest to the highest value of this field
     */
    public Comparator<Product> getComparator() {
        return comparator;
    }

    /**
     * Finds a field by its key, ignoring case.
     *
     * @param text text typed by the user, e.g. {@code "price"}
     * @return the matching constant
     * @throws IllegalArgumentException if the text is not a known field
     */
    public static SortField parse(String text) {
        if (text != null) {
            for (SortField field : values()) {
                if (field.key.equalsIgnoreCase(text.trim())) {
                    return field;
                }
            }
        }
        String allowed = Arrays.stream(values()).map(SortField::getKey).collect(Collectors.joining(", "));
        throw new IllegalArgumentException("Cannot sort by '" + text + "'. Allowed: " + allowed);
    }
}
