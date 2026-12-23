package com.warehouse.entity;

/**
 * A registered user of the application.
 *
 * @param name         name of the user
 * @param email        email address, used to sign in
 * @param phone        phone number
 * @param passwordHash protected form of the password; the password itself is never stored
 */
public record User(String name, String email, String phone, String passwordHash) {

    public User {
        name = Product.requireText(name, "name");
        email = Product.requireText(email, "email");
        phone = Product.requireText(phone, "phone");
        passwordHash = Product.requireText(passwordHash, "password hash");
    }

    /** Leaves out the password hash, so it can never appear in a log. */
    @Override
    public String toString() {
        return "User{name=" + name + ", email=" + email + ", phone=" + phone + "}";
    }
}
