package com.warehouse.dao;

import com.warehouse.entity.Product;

/**
 * Describes one data file: its name and how a line of it becomes a {@link Product}.
 * Supporting a new data format means writing a new implementation of this interface.
 */
public interface ProductSource {

    /**
     * @return name of the data file, e.g. {@code clothing.csv}
     */
    String getFileName();

    /**
     * Converts one line of the data file to a product.
     *
     * @param line a data line of the file (not the header)
     * @return the product
     * @throws IllegalArgumentException if the line is damaged or contains invalid values
     */
    Product parse(String line);
}
