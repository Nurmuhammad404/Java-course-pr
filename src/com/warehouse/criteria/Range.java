package com.warehouse.criteria;

/**
 * A closed number range {@code [min, max]}. Either end can be open
 * ({@link Double#NEGATIVE_INFINITY} / {@link Double#POSITIVE_INFINITY}).
 *
 * @param min lowest accepted value
 * @param max highest accepted value
 */
public record Range(double min, double max) {

    /**
     * @throws IllegalArgumentException if a value is not a number or {@code min} is bigger than {@code max}
     */
    public Range {
        if (Double.isNaN(min) || Double.isNaN(max)) {
            throw new IllegalArgumentException("Range values must be numbers");
        }
        if (min > max) {
            throw new IllegalArgumentException("Range start " + min + " is bigger than its end " + max);
        }
    }

    /**
     * @param value the number to check
     * @return {@code true} if the value is inside the range (ends included)
     */
    public boolean contains(double value) {
        return value >= min && value <= max;
    }

    /**
     * Reads a range typed by the user. Supported forms:
     * <ul>
     *     <li>{@code 20-80} - from 20 to 80</li>
     *     <li>{@code 20-} - 20 or more</li>
     *     <li>{@code -80} - 80 or less</li>
     *     <li>{@code 50} - exactly 50</li>
     * </ul>
     *
     * @param text the text to read
     * @return the range
     * @throws IllegalArgumentException if the text is not a valid range
     */
    public static Range parse(String text) {
        if (text == null || text.isBlank()) {
            throw new IllegalArgumentException("Range must not be empty");
        }
        String value = text.trim();
        int dash = value.indexOf('-');
        if (dash < 0) {
            double exact = parseNumber(value);
            return new Range(exact, exact);
        }
        String left = value.substring(0, dash).trim();
        String right = value.substring(dash + 1).trim();
        if (left.isEmpty() && right.isEmpty()) {
            throw new IllegalArgumentException("Range '" + text + "' has no numbers");
        }
        double min = left.isEmpty() ? Double.NEGATIVE_INFINITY : parseNumber(left);
        double max = right.isEmpty() ? Double.POSITIVE_INFINITY : parseNumber(right);
        return new Range(min, max);
    }

    private static double parseNumber(String text) {
        try {
            double number = Double.parseDouble(text);
            if (Double.isNaN(number) || Double.isInfinite(number)) {
                throw new NumberFormatException();
            }
            return number;
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("'" + text + "' is not a valid number");
        }
    }
}
