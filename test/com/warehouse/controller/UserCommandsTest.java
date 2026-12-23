package com.warehouse.controller;

import com.warehouse.dao.CsvUserDao;
import com.warehouse.i18n.Language;
import com.warehouse.service.ServiceFactory;
import com.warehouse.service.UserServiceImpl;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the commands signup, signin, profile and signout.
 */
class UserCommandsTest {

    private static final String SIGN_UP = "signup name=\"Ali Valiyev\" email=ali@mail.uz phone=+998901234567 password=secret1";

    @TempDir
    Path dir;

    private final Controller controller = new ControllerImpl();

    @BeforeEach
    void setUp() {
        ServiceFactory.reset();
        ServiceFactory.initUserService(new UserServiceImpl(new CsvUserDao(dir.resolve("users.csv"))));
    }

    @AfterEach
    void tearDown() {
        ServiceFactory.reset();
        Language.setCurrent(Language.ENGLISH);
    }

    private Response run(String text) {
        return controller.execute(new Request(text));
    }

    @Test
    void profileShowsTheSignedInUserOnly() {
        assertFalse(run("profile").ok());
        assertEquals("Welcome, Ali Valiyev!", run(SIGN_UP).text());

        String profile = run("profile").text();
        assertTrue(profile.contains("Ali Valiyev"));
        assertTrue(profile.contains("ali@mail.uz"));
        assertTrue(profile.contains("+998901234567"));
        assertFalse(profile.contains("secret1"));

        assertTrue(run("signout").ok());
        assertFalse(run("profile").ok());
    }

    @Test
    void signInNeedsTheCorrectPassword() {
        run(SIGN_UP);
        run("signout");
        assertEquals("Wrong email or password.", run("signin email=ali@mail.uz password=secret2").text());
        assertTrue(run("signin email=ali@mail.uz password=secret1").ok());
    }

    @Test
    void missingParameterIsReported() {
        Response response = run("signin email=ali@mail.uz");
        assertFalse(response.ok());
        assertTrue(response.text().contains("'password'"));
    }

    @Test
    void errorsAreShownInTheChosenLanguage() {
        Language.setCurrent(Language.UZBEK);
        assertEquals("Email yoki parol noto'g'ri.", run("signin email=a@b.uz password=secret1").text());
        assertEquals("'price' uchun noto'g'ri qiymat: abc", run("find price=abc").text());
    }
}
