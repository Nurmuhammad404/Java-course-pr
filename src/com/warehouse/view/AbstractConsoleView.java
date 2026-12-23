package com.warehouse.view;

import com.warehouse.controller.Controller;
import com.warehouse.controller.ControllerFactory;
import com.warehouse.controller.Response;
import com.warehouse.i18n.Text;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Common part of the views that work in a terminal: banner, reading a line, printing an answer.
 * <p>
 * The input and output streams are given from outside, so the views can be tested without a keyboard.
 */
abstract class AbstractConsoleView implements View {

    /** Longest line that is accepted from the user. */
    static final int MAX_INPUT_LENGTH = 500;

    private final Scanner scanner;
    private final PrintStream output;
    private final AppInfo info;

    /**
     * @param input  where the user's text comes from, e.g. {@code System.in}
     * @param output where everything is printed, e.g. {@code System.out}
     * @param info   data for the banner
     */
    AbstractConsoleView(InputStream input, PrintStream output, AppInfo info) {
        // System.in must stay open, so the scanner is not closed
        this.scanner = new Scanner(input, StandardCharsets.UTF_8);
        this.output = output;
        this.info = info;
    }

    @Override
    public void start() {
        Controller controller = ControllerFactory.getInstance();
        printBanner();
        try {
            run(controller);
        } catch (InputEndedException e) {
            // end of input (for example Ctrl+D): leave like after "exit"
            print("");
            print(Text.INPUT_ENDED.get());
        }
    }

    @Override
    public void crash() {
        print(Text.CRASH.get());
    }

    /**
     * Talks to the user until they want to exit.
     *
     * @param controller carries out the requests of the user
     */
    protected abstract void run(Controller controller);

    protected AppInfo getInfo() {
        return info;
    }

    protected void print(String text) {
        output.println(text);
    }

    protected void printError(String text) {
        print(Text.ERROR.get() + text);
    }

    protected void printResponse(Response response) {
        if (response.ok()) {
            print(response.text());
        } else {
            printError(response.text());
        }
        print("");
    }

    /**
     * Asks the user for one line of text. Too long lines are refused and asked again.
     *
     * @param prompt text shown before the cursor
     * @return the typed text without surrounding spaces; may be empty
     */
    protected String readLine(String prompt) {
        while (true) {
            output.print(prompt);
            output.flush();
            if (!scanner.hasNextLine()) {
                throw new InputEndedException();
            }
            String line = scanner.nextLine().trim();
            if (line.length() <= MAX_INPUT_LENGTH) {
                return line;
            }
            printError(Text.TOO_LONG.get(MAX_INPUT_LENGTH));
        }
    }

    private void printBanner() {
        String[] lines = {
                info.name(),
                Text.VERSION.get() + " " + info.version() + "  |  " + Text.CREATED_ON.get() + " " + info.createdOn(),
                Text.DEVELOPER.get() + ": " + info.developerName() + " <" + info.developerEmail() + ">"
        };
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, line.length());
        }
        String border = "=".repeat(width + 2);
        print(border);
        for (String line : lines) {
            print(" " + line);
        }
        print(border);
        print("");
    }

    /** There is nothing more to read. Leaves all open menus at once. */
    private static final class InputEndedException extends RuntimeException {
        private static final long serialVersionUID = 1L;
    }
}
