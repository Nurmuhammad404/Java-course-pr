package com.warehouse.view;

import com.warehouse.controller.Controller;
import com.warehouse.controller.Request;
import com.warehouse.controller.Response;

import java.io.InputStream;
import java.io.PrintStream;

/**
 * Interface for typed commands such as {@code find brand=Nike price=50-150}. Chosen with
 * {@code view.type=console} in the settings.
 */
public class ConsoleView extends AbstractConsoleView {

    private static final String PROMPT = "> ";
    private static final String MENU_COMMAND = "help";

    /**
     * @param input  where the user's commands come from, e.g. {@code System.in}
     * @param output where everything is printed, e.g. {@code System.out}
     * @param info   data for the banner
     */
    public ConsoleView(InputStream input, PrintStream output, AppInfo info) {
        super(input, output, info);
    }

    @Override
    protected void run(Controller controller) {
        printResponse(controller.execute(new Request(MENU_COMMAND)));
        boolean running = true;
        while (running) {
            String line = readLine(PROMPT);
            if (!line.isEmpty()) {
                Response response = controller.execute(new Request(line));
                printResponse(response);
                running = !response.exit();
            }
        }
    }
}
