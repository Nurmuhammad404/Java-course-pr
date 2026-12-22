package com.warehouse.entity;

import java.util.Arrays;

/**
 * The group of customers a product is made for.
 */
public enum Gender {
    MEN("Men"),
    WOMEN("Women"),
    KIDS("Kids"),
    UNISEX("Unisex");

    private final String label;

    Gender(String label) {
        this.label = label;
    }

    /**
     * @return a readable name, e.g. {@code "Men"}
     */
    public String getLabel() {
        return label;
    }

    /**
     * Finds a gender by its name, ignoring case and surrounding spaces.
     *
     * @param text text such as {@code "men"} or {@code "UNISEX"}
     * @return the matching constant
     * @throws IllegalArgumentException if the text is not a known gender
     */
    public static Gender parse(String text) {
        if (text != null) {
            String value = text.trim();
            for (Gender gender : values()) {
                if (gender.name().equalsIgnoreCase(value)) {
                    return gender;
                }
            }
        }
        throw new IllegalArgumentException("Unknown gender '" + text + "'. Allowed: "
                + Arrays.toString(values()).toLowerCase());
    }
}
