package com.warehouse.controller;

/**
 * Thrown when the user's input is not valid. The message is written for the user.
 */
public class CommandException extends Exception {

    private static final long serialVersionUID = 1L;

    public CommandException(String message) {
        super(message);
    }
}
