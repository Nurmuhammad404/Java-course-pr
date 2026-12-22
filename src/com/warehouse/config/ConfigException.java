package com.warehouse.config;

/**
 * Thrown when the settings file is missing, unreadable or contains wrong values.
 * The message says what to fix.
 */
public class ConfigException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public ConfigException(String message) {
        super(message);
    }

    public ConfigException(String message, Throwable cause) {
        super(message, cause);
    }
}
