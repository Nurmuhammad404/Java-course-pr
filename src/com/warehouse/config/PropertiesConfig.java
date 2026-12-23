package com.warehouse.config;

import com.warehouse.controller.ControllerFactory;
import com.warehouse.controller.ControllerImpl;
import com.warehouse.dao.ClothingCsvSource;
import com.warehouse.dao.CsvProductDao;
import com.warehouse.dao.CsvUserDao;
import com.warehouse.dao.DaoFactory;
import com.warehouse.dao.FootwearCsvSource;
import com.warehouse.service.ProductServiceImpl;
import com.warehouse.service.ServiceFactory;
import com.warehouse.service.UserServiceImpl;
import com.warehouse.view.AppInfo;
import com.warehouse.view.ConsoleView;
import com.warehouse.view.MenuView;
import com.warehouse.view.View;
import com.warehouse.view.ViewFactory;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/**
 * Reads the settings from a {@code .properties} file and builds the application from them.
 * Which implementation of a layer is used depends on the settings, so changing the data
 * storage or the user interface does not need any change in the other layers.
 */
public class PropertiesConfig implements Config {

    private final Path file;
    private final InputStream input;
    private final PrintStream output;

    /**
     * Creates a config whose view uses the keyboard and the screen.
     *
     * @param file the settings file
     */
    public PropertiesConfig(Path file) {
        this(file, System.in, System.out);
    }

    /**
     * @param file   the settings file
     * @param input  where the view reads commands from
     * @param output where the view prints to
     */
    public PropertiesConfig(Path file, InputStream input, PrintStream output) {
        this.file = file;
        this.input = input;
        this.output = output;
    }

    @Override
    public void init() {
        Properties properties = load();
        initDao(properties);
        initService();
        initController();
        initView(properties);
    }

    private Properties load() {
        if (!Files.isRegularFile(file)) {
            throw new ConfigException("Settings file not found: " + file);
        }
        Properties properties = new Properties();
        try (BufferedReader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
            properties.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            throw new ConfigException("Cannot read settings file " + file + ": " + e.getMessage(), e);
        }
        return properties;
    }

    private void initDao(Properties properties) {
        String type = required(properties, "dao.type");
        switch (type) {
            case "csv" -> {
                Path dataDir = baseDir().resolve(required(properties, "data.dir"));
                DaoFactory.init(new CsvProductDao(dataDir, List.of(
                        new ClothingCsvSource(required(properties, "data.clothing")),
                        new FootwearCsvSource(required(properties, "data.footwear")))));
                DaoFactory.initUserDao(new CsvUserDao(dataDir.resolve(required(properties, "data.users"))));
            }
            default -> throw new ConfigException("Unsupported dao.type '" + type + "'. Supported: csv");
        }
    }

    private void initService() {
        // the services get the DAOs from the factory, they never create one themselves
        ServiceFactory.init(new ProductServiceImpl(DaoFactory.getInstance()));
        ServiceFactory.initUserService(new UserServiceImpl(DaoFactory.getUserDao()));
    }

    private void initController() {
        ControllerFactory.init(new ControllerImpl());
    }

    private void initView(Properties properties) {
        String type = required(properties, "view.type");
        AppInfo info = new AppInfo(
                required(properties, "app.name"),
                required(properties, "app.version"),
                required(properties, "app.date"),
                required(properties, "developer.name"),
                required(properties, "developer.email"),
                required(properties, "developer.phone"));
        View view = switch (type) {
            case "menu" -> new MenuView(input, output, info);
            case "console" -> new ConsoleView(input, output, info);
            default -> throw new ConfigException("Unsupported view.type '" + type + "'. Supported: menu, console");
        };
        ViewFactory.init(view);
    }

    /** Relative paths in the settings file are relative to the folder of the file. */
    private Path baseDir() {
        Path parent = file.toAbsolutePath().getParent();
        return parent == null ? Path.of("") : parent;
    }

    private String required(Properties properties, String key) {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ConfigException("Setting '" + key + "' is missing in " + file);
        }
        return value.trim();
    }
}
