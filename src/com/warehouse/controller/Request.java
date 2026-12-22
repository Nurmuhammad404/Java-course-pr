package com.warehouse.controller;

/**
 * A request from the user interface to the controller: one line of text, such as
 * {@code find brand=Nike price=50-100}.
 *
 * @param text the text typed by the user, not null
 */
public record Request(String text) {

    public Request {
        if (text == null) {
            throw new IllegalArgumentException("Request text must not be null");
        }
    }
}
