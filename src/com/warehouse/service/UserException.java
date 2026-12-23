package com.warehouse.service;

/**
 * Thrown when a user cannot sign up or sign in because of what they typed. The reason is a
 * constant, so the upper layers can show it in the language of the user.
 */
public class UserException extends ServiceException {

    private static final long serialVersionUID = 1L;

    /** What is wrong with the input. */
    public enum Reason {
        BAD_NAME, BAD_EMAIL, BAD_PHONE, SHORT_PASSWORD, EMAIL_TAKEN, WRONG_LOGIN
    }

    private final Reason reason;

    public UserException(Reason reason) {
        super("User input was rejected: " + reason);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
