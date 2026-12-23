package com.warehouse.view;

import com.warehouse.controller.Controller;
import com.warehouse.controller.ControllerFactory;
import com.warehouse.controller.Response;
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
 * The keyboard and the screen are replaced by in-memory streams, and the controller by a fake.
 */
class ConsoleViewTest {

    private static final AppInfo INFO = new AppInfo("Test Warehouse", "9.9", "2026-01-02",
            "Jane Doe", "jane@example.com", "+111");

    private final List<String> received = new ArrayList<>();
    private final ByteArrayOutputStream screen = new ByteArrayOutputStream();

    @AfterEach
    void tearDown() {
        ControllerFactory.reset();
    }

    /** A fake controller: records the requests, answers "exit" with a goodbye and "bad" with an error. */
    private void useFakeController() {
        Controller fake = request -> {
            received.add(request.text());
            return switch (request.text()) {
                case "exit" -> Response.goodbye("Bye");
                case "bad" -> Response.failure("It did not work");
                default -> Response.success("Answer to " + request.text());
            };
        };
        ControllerFactory.init(fake);
    }

    private String runWithInput(String keyboardText) {
        useFakeController();
        ConsoleView view = new ConsoleView(
                new ByteArrayInputStream(keyboardText.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(screen, true, StandardCharsets.UTF_8),
                INFO);
        view.start();
        return screen.toString(StandardCharsets.UTF_8);
    }

    @Test
    void showsBannerWithApplicationAndDeveloperInfo() {
        String text = runWithInput("exit\n");
        assertTrue(text.contains("Test Warehouse"));
        assertTrue(text.contains("Version 9.9"));
        assertTrue(text.contains("2026-01-02"));
        assertTrue(text.contains("Jane Doe"));
        assertTrue(text.contains("jane@example.com"));
    }

    @Test
    void showsTheMenuBeforeTheFirstCommand() {
        String text = runWithInput("exit\n");
        assertEquals("help", received.get(0));
        assertTrue(text.indexOf("Answer to help") < text.indexOf("> "));
    }

    @Test
    void sendsEveryCommandToTheControllerAndPrintsTheAnswer() {
        String text = runWithInput("find brand=Nike\nlist\nexit\n");
        assertEquals(List.of("help", "find brand=Nike", "list", "exit"), received);
        assertTrue(text.contains("Answer to find brand=Nike"));
        assertTrue(text.contains("Answer to list"));
        assertTrue(text.contains("Bye"));
    }

    @Test
    void stopsAfterExitAndIgnoresTheRest() {
        runWithInput("exit\nlist\n");
        assertEquals(List.of("help", "exit"), received);
    }

    @Test
    void failedResponseIsPrintedAsError() {
        String text = runWithInput("bad\nexit\n");
        assertTrue(text.contains("Error: It did not work"));
    }

    @Test
    void blankLinesAreNotSentToTheController() {
        runWithInput("\n   \n\t\nlist\nexit\n");
        assertEquals(List.of("help", "list", "exit"), received);
    }

    @Test
    void surroundingSpacesAreRemoved() {
        runWithInput("   list   \nexit\n");
        assertEquals("list", received.get(1));
    }

    @Test
    void tooLongCommandIsRejectedByTheView() {
        String longLine = "find name=" + "x".repeat(ConsoleView.MAX_INPUT_LENGTH);
        String text = runWithInput(longLine + "\nexit\n");
        assertEquals(List.of("help", "exit"), received);
        assertTrue(text.contains("too long"));
    }

    @Test
    void endOfInputEndsTheLoopWithoutError() {
        String text = runWithInput("list\n");
        assertEquals(List.of("help", "list"), received);
        assertTrue(text.contains("Goodbye"));
    }

    @Test
    void emptyInputEndsTheLoop() {
        runWithInput("");
        assertEquals(List.of("help"), received);
    }

    @Test
    void crashPrintsAFriendlyMessage() {
        ConsoleView view = new ConsoleView(new ByteArrayInputStream(new byte[0]),
                new PrintStream(screen, true, StandardCharsets.UTF_8), AppInfo.UNKNOWN);
        view.crash();
        String text = screen.toString(StandardCharsets.UTF_8);
        assertTrue(text.contains("Sorry"));
        assertFalse(text.contains("Exception"));
    }
}
