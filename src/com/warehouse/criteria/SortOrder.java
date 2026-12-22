package com.warehouse.criteria;

/**
 * Direction of sorting.
 */
public enum SortOrder {
    ASC, DESC;

    /**
     * Finds an order by name, ignoring case. {@code asc} and {@code desc} are accepted.
     *
     * @param text text typed by the user
     * @return the matching constant
     * @throws IllegalArgumentException if the text is not a known order
     */
    public static SortOrder parse(String text) {
        if (text != null) {
            for (SortOrder order : values()) {
                if (order.name().equalsIgnoreCase(text.trim())) {
                    return order;
                }
            }
        }
        throw new IllegalArgumentException("Unknown sort order '" + text + "'. Allowed: asc, desc");
    }
}
