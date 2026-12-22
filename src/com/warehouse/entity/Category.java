package com.warehouse.entity;

import java.util.Arrays;

/**
 * Product category. Every category is stored in its own data file.
 */
public enum Category {
    CLOTHING("Clothing", "clothes"),
    FOOTWEAR("Footwear", "shoes");

    private final String label;
    private final String alias;

    Category(String label, String alias) {
        this.label = label;
        this.alias = alias;
    }

    /**
     * @return a readable name, e.g. {@code "Clothing"}
     */
    public String getLabel() {
        return label;
    }

    /**
     * Finds a category by its name or by a short alias ({@code clothes}, {@code shoes}).
     * Case and surrounding spaces are ignored.
     *
     * @param text the text typed by the user
     * @return the matching constant
     * @throws IllegalArgumentException if the text is not a known category
     */
    public static Category parse(String text) {
        if (text != null) {
            String value = text.trim();
            for (Category category : values()) {
                if (category.name().equalsIgnoreCase(value) || category.alias.equalsIgnoreCase(value)) {
                    return category;
                }
            }
        }
        throw new IllegalArgumentException("Unknown category '" + text + "'. Allowed: "
                + Arrays.toString(values()).toLowerCase());
    }
}
