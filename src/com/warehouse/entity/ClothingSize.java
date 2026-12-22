package com.warehouse.entity;

import java.util.Arrays;

/**
 * Standard clothing sizes, from the smallest to the biggest.
 */
public enum ClothingSize {
    XS, S, M, L, XL, XXL;

    /**
     * Finds a size by its name, ignoring case and surrounding spaces.
     *
     * @param text text such as {@code "m"} or {@code "XL"}
     * @return the matching constant
     * @throws IllegalArgumentException if the text is not a known size
     */
    public static ClothingSize parse(String text) {
        if (text != null) {
            String value = text.trim();
            for (ClothingSize size : values()) {
                if (size.name().equalsIgnoreCase(value)) {
                    return size;
                }
            }
        }
        throw new IllegalArgumentException("Unknown clothing size '" + text + "'. Allowed: "
                + Arrays.toString(values()));
    }
}
