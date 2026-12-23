package com.warehouse.service;

import com.warehouse.dao.DaoException;
import com.warehouse.dao.UserDao;
import com.warehouse.entity.User;
import com.warehouse.service.UserException.Reason;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests registration and sign-in with a fake DAO that keeps the users in a map.
 */
class UserServiceImplTest {

    private final Map<String, User> stored = new HashMap<>();
    private final UserService service = new UserServiceImpl(new UserDao() {
        @Override
        public Optional<User> findByEmail(String email) {
            return Optional.ofNullable(stored.get(email));
        }

        @Override
        public void save(User user) {
            stored.put(user.email(), user);
        }
    });

    private User signUpAli() throws ServiceException {
        return service.signUp("Ali", "ali@mail.uz", "+998 (90) 123-45-67", "secret1");
    }

    @Test
    void signUpStoresTheUserAndSignsIn() throws ServiceException {
        User user = signUpAli();
        assertEquals("+998901234567", user.phone());
        assertEquals(user, stored.get("ali@mail.uz"));
        assertEquals(Optional.of(user), service.getCurrentUser());
        assertFalse(user.passwordHash().contains("secret1"));
    }

    @ParameterizedTest
    @CsvSource(nullValues = "null", value = {
            "null, ali@mail.uz, 998901234567, secret1, BAD_NAME",
            "' ', ali@mail.uz, 998901234567, secret1, BAD_NAME",
            "A;li, ali@mail.uz, 998901234567, secret1, BAD_NAME",
            "Ali, null, 998901234567, secret1, BAD_EMAIL",
            "Ali, ali, 998901234567, secret1, BAD_EMAIL",
            "Ali, ali@mail, 998901234567, secret1, BAD_EMAIL",
            "Ali, a;li@mail.uz, 998901234567, secret1, BAD_EMAIL",
            "Ali, ali@mail.uz, null, secret1, BAD_PHONE",
            "Ali, ali@mail.uz, 123, secret1, BAD_PHONE",
            "Ali, ali@mail.uz, phone-number, secret1, BAD_PHONE",
            "Ali, ali@mail.uz, 998901234567, null, SHORT_PASSWORD",
            "Ali, ali@mail.uz, 998901234567, 12345, SHORT_PASSWORD"
    })
    void wrongInputIsRejected(String name, String email, String phone, String password, Reason reason) {
        UserException e = assertThrows(UserException.class, () -> service.signUp(name, email, phone, password));
        assertEquals(reason, e.getReason());
        assertTrue(stored.isEmpty());
        assertTrue(service.getCurrentUser().isEmpty());
    }

    @Test
    void emailCanBeRegisteredOnlyOnce() throws ServiceException {
        signUpAli();
        UserException e = assertThrows(UserException.class, this::signUpAli);
        assertEquals(Reason.EMAIL_TAKEN, e.getReason());
    }

    @Test
    void signOutAndSignInAgain() throws ServiceException {
        User user = signUpAli();
        service.signOut();
        assertTrue(service.getCurrentUser().isEmpty());
        assertEquals(user, service.signIn("ali@mail.uz", "secret1"));
        assertEquals(Optional.of(user), service.getCurrentUser());
    }

    @Test
    void wrongPasswordAndUnknownEmailGiveTheSameReason() throws ServiceException {
        signUpAli();
        service.signOut();
        assertEquals(Reason.WRONG_LOGIN, assertThrows(UserException.class,
                () -> service.signIn("ali@mail.uz", "wrong-password")).getReason());
        assertEquals(Reason.WRONG_LOGIN, assertThrows(UserException.class,
                () -> service.signIn("nobody@mail.uz", "secret1")).getReason());
        assertTrue(service.getCurrentUser().isEmpty());
    }

    @Test
    void samePasswordHasDifferentHashes() {
        String first = PasswordHasher.hash("secret1");
        assertNotEquals(first, PasswordHasher.hash("secret1"));
        assertTrue(PasswordHasher.matches("secret1", first));
        assertFalse(PasswordHasher.matches("Secret1", first));
        assertFalse(PasswordHasher.matches("secret1", "damaged"));
        assertFalse(PasswordHasher.matches("secret1", "not base64!:x"));
    }

    @Test
    void daoFailureBecomesServiceException() {
        UserService failing = new UserServiceImpl(new UserDao() {
            @Override
            public Optional<User> findByEmail(String email) throws DaoException {
                throw new DaoException("disk is broken");
            }

            @Override
            public void save(User user) throws DaoException {
                throw new DaoException("disk is broken");
            }
        });
        ServiceException e = assertThrows(ServiceException.class, () -> failing.signIn("a@b.uz", "secret1"));
        assertEquals("disk is broken", e.getMessage());
        assertThrows(ServiceException.class, () -> failing.signUp("Ali", "a@b.uz", "998901234567", "secret1"));
    }
}
