package com.warehouse.view;

import com.warehouse.controller.Controller;
import com.warehouse.controller.ControllerFactory;
import com.warehouse.controller.Request;
import com.warehouse.controller.Response;

import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Command line interface: shows a banner and the menu, then reads a command, sends it to the
 * controller and prints the answer, until the controller says the user wants to exit.
 * <p>
 * The input and output streams are given from outside, so the view can be tested without a keyboard.
 */
public class ConsoleView implements View {

    /** Longest command line that is sent to the controller. */
    static final int MAX_INPUT_LENGTH = 500;

    private static final String PROMPT = "> ";
    private static final String ERROR_PREFIX = "Error: ";
    private static final String MENU_COMMAND = "help";

    private final InputStream input;
    private final PrintStream output;
    private final AppInfo info;

    /**
     * @param input  where the user's commands come from, e.g. {@code System.in}
     * @param output where everything is printed, e.g. {@code System.out}
     * @param info   data for the banner
     */
    public ConsoleView(InputStream input, PrintStream output, AppInfo info) {
        this.input = input;
        this.output = output;
        this.info = info;
    }

    @Override
    public void start() {
        Controller controller = ControllerFactory.getInstance();
        printBanner();
        printResponse(controller.execute(new Request(MENU_COMMAND)));

        // System.in must stay open, so the scanner is not closed
        Scanner scanner = new Scanner(input, StandardCharsets.UTF_8);
        boolean running = true;
        while (running) {
            output.print(PROMPT);
            output.flush();
            if (!scanner.hasNextLine()) {
                // end of input (for example Ctrl+D): leave like after "exit"
                output.println();
                output.println("Input ended. Goodbye!");
                break;
            }
            String line = scanner.nextLine().trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.length() > MAX_INPUT_LENGTH) {
                output.println(ERROR_PREFIX + "the command is too long (more than " + MAX_INPUT_LENGTH
                        + " characters).");
                continue;
            }
            Response response = controller.execute(new Request(line));
            printResponse(response);
            running = !response.exit();
        }
    }

    @Override
    public void crash() {
        output.println("Sorry, something went wrong and the application must stop. "
                + "The details are saved in logs/app.log.");
    }

    private void printBanner() {
        String[] lines = {
                info.name(),
                "Version " + info.version() + "  |  Created on " + info.createdOn(),
                "Developer: " + info.developerName() + " <" + info.developerEmail() + ">"
        };
        int width = 0;
        for (String line : lines) {
            width = Math.max(width, line.length());
        }
        String border = "=".repeat(width + 2);
        output.println(border);
        for (String line : lines) {
            output.println(" " + line);
        }
        output.println(border);
        output.println();
    }

    private void printResponse(Response response) {
        output.println(response.ok() ? response.text() : ERROR_PREFIX + response.text());
        output.println();
    }
}
