package com.warehouse.dao;

/**
 * Thrown when the data layer cannot deliver the data, e.g. a data file is missing or unreadable.
 */
public class DaoException extends Exception {

    private static final long serialVersionUID = 1L;

    public DaoException(String message) {
        super(message);
    }

    public DaoException(String message, Throwable cause) {
        super(message, cause);
    }
}
