package com.warehouse.view;

import com.warehouse.controller.ControllerFactory;
import com.warehouse.controller.Response;
import com.warehouse.i18n.Language;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Types numbers and answers into the menus and checks which requests a fake controller receives.
 */
class MenuViewTest {

    private static final AppInfo INFO = new AppInfo("Test Warehouse", "9.9", "2026-01-02",
            "Jane Doe", "jane@example.com", "+1112223344");
    private static final String[] SIGN_IN = {"1", "ali@mail.uz", "secret1"};
    private static final String SIGN_IN_REQUEST = "signin email=\"ali@mail.uz\" password=\"secret1\"";

    private final List<String> received = new ArrayList<>();

    @AfterEach
    void tearDown() {
        ControllerFactory.reset();
        Language.setCurrent(Language.ENGLISH);
    }

    /** Runs the view; the fake controller refuses requests that contain "wrong". */
    private String type(String... lines) {
        ControllerFactory.init(request -> {
            received.add(request.text());
            return request.text().contains("wrong") ? Response.failure("refused") : Response.success("done");
        });
        ByteArrayOutputStream screen = new ByteArrayOutputStream();
        new MenuView(new ByteArrayInputStream((String.join("\n", lines) + "\n").getBytes(StandardCharsets.UTF_8)),
                new PrintStream(screen, true, StandardCharsets.UTF_8), INFO).start();
        return screen.toString(StandardCharsets.UTF_8);
    }

    /** Signs in, types the lines and returns the requests that were sent after signing in. */
    private List<String> requestsAfterSignIn(String... lines) {
        List<String> all = new ArrayList<>(List.of(SIGN_IN));
        all.addAll(List.of(lines));
        type(all.toArray(new String[0]));
        assertEquals(SIGN_IN_REQUEST, received.get(0));
        return received.subList(1, received.size());
    }

    @Test
    void showsBannerAndStartMenuFirst() {
        String text = type("0");
        assertTrue(text.contains("Test Warehouse"));
        assertTrue(text.contains("Version 9.9"));
        assertTrue(text.contains("Jane Doe"));
        assertTrue(text.contains("1. Sign in"));
        assertTrue(text.contains("2. Sign up"));
        assertFalse(text.contains("Main menu"), "products are hidden before sign in");
        assertEquals(List.of("exit"), received);
    }

    @Test
    void refusedSignInStaysInTheStartMenu() {
        String text = type("1", "ali@mail.uz", "wrong", "0");
        assertTrue(text.contains("Error: refused"));
        assertFalse(text.contains("Main menu"));
    }

    @Test
    void signUpSendsAllAnswers() {
        String text = type("2", "Ali Valiyev", "ali@mail.uz", "+998901234567", "secret1", "0");
        assertEquals("signup name=\"Ali Valiyev\" email=\"ali@mail.uz\" phone=\"+998901234567\" password=\"secret1\"",
                received.get(0));
        assertTrue(text.contains("Main menu"));
    }

    @Test
    void profileAndSignOut() {
        assertEquals(List.of("profile", "signout", "exit"), requestsAfterSignIn("1", "5", "0"));
    }

    @Test
    void contactShowsNameEmailAndPhoneOfTheDeveloper() {
        String text = type("1", "ali@mail.uz", "secret1", "3", "0");
        assertTrue(text.contains("Name: Jane Doe"));
        assertTrue(text.contains("Email: jane@example.com"));
        assertTrue(text.contains("Phone: +1112223344"));
    }

    @Test
    void showAllProductsInTheChosenOrder() {
        assertEquals(List.of("list category=\"clothing\" sort=\"name\"",
                        "list category=\"footwear\" sort=\"price\" order=\"desc\"",
                        "list sort=\"quantity\"", "stats", "exit"),
                requestsAfterSignIn("2", "1", "1", "1", "0", "2", "1", "4", "0", "3", "1", "5", "0", "4", "0", "0"));
    }

    @Test
    void searchSendsOnlyTheAnsweredQuestions() {
        assertEquals(List.of("list category=\"footwear\" name=\"air max\" size=\"42\" price=\"50-150\"", "exit"),
                requestsAfterSignIn("2", "2", "2", "air max", "", "", "", "42", "50-150", "0", "0", "0"));
    }

    @Test
    void findById() {
        assertEquals(List.of("find id=\"C001\"", "exit"),
                requestsAfterSignIn("2", "3", "3", "C001", "0", "0", "0"));
    }

    @Test
    void wrongChoicesAndEmptyAnswersAreAskedAgain() {
        String text = type("9", "abc", "", "-1", "1", "", "a\"b", "ali@mail.uz", "secret1", "0");
        assertEquals(4, text.split("Please enter a number from 0 to 3", -1).length - 1);
        assertTrue(text.contains("This cannot be empty."));
        assertTrue(text.contains("do not use the \" character"));
        assertEquals(List.of(SIGN_IN_REQUEST, "exit"), received);
    }

    @Test
    void languageCanBeChangedToUzbekAndBack() {
        String text = type("3", "2", "3", "1", "0");
        assertTrue(text.contains("Til o'zbekchaga o'zgartirildi."));
        assertTrue(text.contains("1. Kirish"));
        assertTrue(text.contains("The language is now English."));
        assertEquals(Language.ENGLISH, Language.getCurrent());
    }

    @Test
    void endOfInputLeavesAllMenus() {
        assertTrue(type("1", "ali@mail.uz", "secret1", "2", "1").contains("Goodbye"));
    }
}
