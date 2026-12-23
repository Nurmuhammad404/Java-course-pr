package com.warehouse.service;

import com.warehouse.entity.User;

import java.util.Optional;

/**
 * Registration and sign-in. The service remembers who is signed in now.
 */
public interface UserService {

    /**
     * Registers a new user and signs them in.
     *
     * @return the new user
     * @throws UserException    if a value is not valid or the email is already registered
     * @throws ServiceException if the data cannot be read or written
     */
    User signUp(String name, String email, String phone, String password) throws ServiceException;

    /**
     * Signs in a registered user.
     *
     * @return the user
     * @throws UserException    if the email or the password is wrong
     * @throws ServiceException if the data cannot be read
     */
    User signIn(String email, String password) throws ServiceException;

    /** Signs out the current user. Does nothing if nobody is signed in. */
    void signOut();

    /**
     * @return the user who is signed in, or an empty Optional
     */
    Optional<User> getCurrentUser();
}
