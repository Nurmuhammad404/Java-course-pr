package com.warehouse.entity;

import java.util.Arrays;

/**
 * Product category. Every category is stored in its own data file.
 */
public enum Category {
    CLOTHING("clothes"),
    FOOTWEAR("shoes");

    private final String alias;

    Category(String alias) {
        this.alias = alias;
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
