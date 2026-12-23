package com.warehouse.dao;

import com.warehouse.entity.User;

import java.util.Optional;

/**
 * Gives the service layer access to the stored users.
 */
public interface UserDao {

    /**
     * @param email the email address to look for, case is ignored
     * @return the user, or an empty Optional if nobody is registered with this email
     * @throws DaoException if the data cannot be read
     */
    Optional<User> findByEmail(String email) throws DaoException;

    /**
     * Stores a new user.
     *
     * @param user the user to store
     * @throws DaoException if the data cannot be written
     */
    void save(User user) throws DaoException;
}
