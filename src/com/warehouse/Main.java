package com.warehouse;

import com.warehouse.config.Config;
import com.warehouse.config.ConfigException;
import com.warehouse.config.PropertiesConfig;
import com.warehouse.view.AppInfo;
import com.warehouse.view.ConsoleView;
import com.warehouse.view.View;
import com.warehouse.view.ViewFactory;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

/**
 * Starts the application.
 * <p>
 * Usage: {@code java com.warehouse.Main [settings-file]}. Without an argument, {@code app.properties}
 * in the current folder is used.
 */
public final class Main {

    private static final String DEFAULT_SETTINGS = "app.properties";
    private static final Path LOG_DIR = Path.of("logs");
    private static final String LOG_FILE = "logs/app.log";

    private static final Logger LOG = Logger.getLogger(Main.class.getName());

    private Main() {
    }

    public static void main(String[] args) {
        setUpLogging();
        Path settings = Path.of(args.length == 0 ? DEFAULT_SETTINGS : args[0]);

        // used to report a failure if the real view cannot be created
        View view = new ConsoleView(System.in, System.out, AppInfo.UNKNOWN);
        try {
            Config config = new PropertiesConfig(settings);
            config.init();
            view = ViewFactory.getInstance();
            view.start();
        } catch (ConfigException e) {
            LOG.log(Level.SEVERE, "Wrong configuration", e);
            System.err.println("Configuration error: " + e.getMessage());
            view.crash();
            System.exit(1);
        } catch (RuntimeException e) {
            LOG.log(Level.SEVERE, "The application stopped because of an unexpected error", e);
            view.crash();
            System.exit(1);
        }
    }

    /**
     * Sends all log messages to a file, so warnings (for example about a damaged data line)
     * do not disturb the user in the console. If the file cannot be created, the default
     * console logging stays on.
     */
    private static void setUpLogging() {
        try {
            Files.createDirectories(LOG_DIR);
            FileHandler fileHandler = new FileHandler(LOG_FILE, true);
            fileHandler.setFormatter(new SimpleFormatter());

            Logger root = Logger.getLogger("");
            for (Handler handler : root.getHandlers()) {
                root.removeHandler(handler);
            }
            root.addHandler(fileHandler);
        } catch (IOException | SecurityException e) {
            System.err.println("Warning: log file cannot be used, messages go to the console. " + e.getMessage());
        }
    }
}
