package com.warehouse.service;

/**
 * Thrown when the service layer cannot do its job, e.g. the data layer fails or the input is not valid.
 */
public class ServiceException extends Exception {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
