package com.warehouse.dao;

import com.warehouse.entity.Gender;
import com.warehouse.entity.Product;

import java.util.Arrays;

/**
 * Base class for CSV files. A line looks like this (fields separated by {@code ;}):
 * <pre>
 * id;name;brand;color;gender;material;price;quantity;[category specific fields]
 * </pre>
 * This class reads the fields every product has; subclasses read the rest and create the product.
 */
public abstract class AbstractCsvSource implements ProductSource {

    /** Separator between the fields of a line. */
    public static final String DELIMITER = ";";

    private static final int COMMON_FIELDS = 8;

    private final String fileName;

    /**
     * @param fileName name of the CSV file, not blank
     */
    protected AbstractCsvSource(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name must not be empty");
        }
        this.fileName = fileName;
    }

    @Override
    public String getFileName() {
        return fileName;
    }

    @Override
    public Product parse(String line) {
        String[] fields = line.split(DELIMITER, -1);
        int expected = COMMON_FIELDS + extraFieldCount();
        if (fields.length != expected) {
            throw new IllegalArgumentException("Expected " + expected + " fields but found " + fields.length);
        }
        BaseData base = new BaseData(
                fields[0].trim(),
                fields[1].trim(),
                fields[2].trim(),
                fields[3].trim(),
                Gender.parse(fields[4]),
                fields[5].trim(),
                parsePrice(fields[6]),
                parseQuantity(fields[7]));
        String[] extra = Arrays.copyOfRange(fields, COMMON_FIELDS, fields.length);
        return create(base, extra);
    }

    /**
     * @return how many fields follow the common ones in a line of this file
     */
    protected abstract int extraFieldCount();

    /**
     * Creates the product of this file's category.
     *
     * @param base  the common fields, already read
     * @param extra the category specific fields as text, exactly {@link #extraFieldCount()} of them
     * @return the product
     * @throws IllegalArgumentException if a value is not valid
     */
    protected abstract Product create(BaseData base, String[] extra);

    private static double parsePrice(String text) {
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid price '" + text.trim() + "'");
        }
    }

    private static int parseQuantity(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid quantity '" + text.trim() + "'");
        }
    }

    /**
     * The fields every product has, as read from a line.
     */
    protected record BaseData(String id, String name, String brand, String color, Gender gender,
                              String material, double price, int quantity) {
    }
}
