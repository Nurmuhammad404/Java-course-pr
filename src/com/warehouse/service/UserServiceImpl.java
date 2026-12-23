package com.warehouse.service;

import com.warehouse.dao.DaoException;
import com.warehouse.dao.UserDao;
import com.warehouse.entity.User;
import com.warehouse.service.UserException.Reason;

import java.util.Optional;

/**
 * Default {@link UserService}. Checks the input and keeps the users in a {@link UserDao}.
 */
public class UserServiceImpl implements UserService {

    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String EMAIL_FORMAT = "[^@\\s;]+@[^@\\s;]+\\.[^@\\s;]+";
    private static final String PHONE_FORMAT = "\\+?[0-9]{7,15}";

    private final UserDao dao;
    private User currentUser;

    /**
     * @param dao where the users are stored, not null
     */
    public UserServiceImpl(UserDao dao) {
        if (dao == null) {
            throw new IllegalArgumentException("DAO must not be null");
        }
        this.dao = dao;
    }

    @Override
    public User signUp(String name, String email, String phone, String password) throws ServiceException {
        // "+998 90 123-45-67" and "+998901234567" are the same number
        String cleanPhone = phone == null ? "" : phone.replaceAll("[\\s()-]", "");
        check(name != null && !name.isBlank() && !name.contains(";"), Reason.BAD_NAME);
        check(email != null && email.matches(EMAIL_FORMAT), Reason.BAD_EMAIL);
        check(cleanPhone.matches(PHONE_FORMAT), Reason.BAD_PHONE);
        check(password != null && password.length() >= MIN_PASSWORD_LENGTH, Reason.SHORT_PASSWORD);
        try {
            check(dao.findByEmail(email).isEmpty(), Reason.EMAIL_TAKEN);
            User user = new User(name, email, cleanPhone, PasswordHasher.hash(password));
            dao.save(user);
            currentUser = user;
            return user;
        } catch (DaoException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    @Override
    public User signIn(String email, String password) throws ServiceException {
        check(email != null && password != null, Reason.WRONG_LOGIN);
        try {
            // one message for both cases, so nobody can find out which emails are registered
            User user = dao.findByEmail(email)
                    .filter(found -> PasswordHasher.matches(password, found.passwordHash()))
                    .orElseThrow(() -> new UserException(Reason.WRONG_LOGIN));
            currentUser = user;
            return user;
        } catch (DaoException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }

    @Override
    public void signOut() {
        currentUser = null;
    }

    @Override
    public Optional<User> getCurrentUser() {
        return Optional.ofNullable(currentUser);
    }

    private static void check(boolean valid, Reason reason) throws UserException {
        if (!valid) {
            throw new UserException(reason);
        }
    }
}
