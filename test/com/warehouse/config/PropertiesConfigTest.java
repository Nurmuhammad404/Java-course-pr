package com.warehouse.config;

import com.warehouse.controller.ControllerFactory;
import com.warehouse.dao.DaoFactory;
import com.warehouse.service.ServiceFactory;
import com.warehouse.view.ViewFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Builds the whole application from temporary files and runs scripted sessions through all layers.
 */
class PropertiesConfigTest {

    private static final String HEADER = "id;name;brand;color;gender;material;price;quantity;type;size\n";

    private static final String SETTINGS = """
            app.name=Test Warehouse
            app.version=2.0
            app.date=2026-05-06
            developer.name=Jane Doe
            developer.email=jane@example.com
            developer.phone=+1112223344
            dao.type=csv
            data.dir=data
            data.clothing=clothing.csv
            data.footwear=footwear.csv
            data.users=users.csv
            view.type=console
            """;

    @TempDir
    Path dir;

    private final ByteArrayOutputStream screen = new ByteArrayOutputStream();

    @BeforeEach
    void setUp() throws IOException {
        Path data = Files.createDirectory(dir.resolve("data"));
        Files.writeString(data.resolve("clothing.csv"), HEADER
                + "C1;Polo;Lacoste;White;Men;Cotton;89.90;12;Polo;M\n"
                + "C2;Jeans;Levis;Blue;Women;Denim;59.00;3;Jeans;S\n");
        Files.writeString(data.resolve("footwear.csv"), HEADER
                + "F1;Air Max;Nike;White;Men;Leather;129.99;8;Sneakers;42\n");
        Files.writeString(dir.resolve("app.properties"), SETTINGS);
    }

    @AfterEach
    void tearDown() {
        ViewFactory.reset();
        ControllerFactory.reset();
        ServiceFactory.reset();
        DaoFactory.reset();
    }

    private PropertiesConfig config(String keyboard) {
        return new PropertiesConfig(dir.resolve("app.properties"),
                new ByteArrayInputStream(keyboard.getBytes(StandardCharsets.UTF_8)),
                new PrintStream(screen, true, StandardCharsets.UTF_8));
    }

    private String session(String keyboard) {
        config(keyboard).init();
        ViewFactory.getInstance().start();
        return screen.toString(StandardCharsets.UTF_8);
    }

    @Test
    void initRegistersAllLayers() {
        config("").init();
        assertNotNull(DaoFactory.getInstance());
        assertNotNull(ServiceFactory.getInstance());
        assertNotNull(ControllerFactory.getInstance());
        assertNotNull(ViewFactory.getInstance());
    }

    @Test
    void sessionShowsBannerMenuAndSearchResult() {
        String text = session("find brand=nike\nexit\n");
        assertTrue(text.contains("Test Warehouse"));
        assertTrue(text.contains("Version 2.0"));
        assertTrue(text.contains("Jane Doe"));
        assertTrue(text.contains("Available commands:"));
        assertTrue(text.contains("F1"));
        assertTrue(text.contains("129.99"));
        assertFalse(text.contains("C1"));
        assertTrue(text.contains("Goodbye!"));
    }

    @Test
    void sessionListsEverythingSorted() {
        String text = session("list sort=price order=desc\nexit\n");
        assertTrue(text.indexOf("F1") < text.indexOf("C1"));
        assertTrue(text.indexOf("C1") < text.indexOf("C2"));
        assertTrue(text.contains("Found 3 product(s)"));
    }

    @Test
    void sessionWithNoResultAndWrongInputKeepsRunning() {
        String text = session("find brand=Unknown\nfind price=abc\nnonsense\nstats\nexit\n");
        assertTrue(text.contains("No products found."));
        assertTrue(text.contains("Error: Invalid value for 'price'"));
        assertTrue(text.contains("Error: Unknown command 'nonsense'"));
        assertTrue(text.contains("Total"));
        assertTrue(text.contains("Goodbye!"));
    }

    @Test
    void menuSessionSignsUpSearchesAndSignsInAgain() throws IOException {
        Files.writeString(dir.resolve("app.properties"), SETTINGS.replace("view.type=console", "view.type=menu"));
        String text = session(String.join("\n",
                "2", "Ali Valiyev", "ali@mail.uz", "+998 90 123-45-67", "secret1", // sign up
                "1",                                                              // profile
                "2", "2", "2", "", "Nike", "", "", "42", "100-150",               // menu, footwear, search
                "0", "0", "5",                                                    // back, back, sign out
                "1", "ALI@mail.uz", "secret1",                                    // sign in again
                "3", "0") + "\n");                                                // contact, exit
        assertTrue(text.contains("Welcome, Ali Valiyev!"));
        assertTrue(text.contains("Phone: +998901234567"), "profile");
        assertTrue(text.contains("Air Max"));
        assertTrue(text.contains("Found 1 product(s)"));
        assertTrue(text.contains("Phone: +1112223344"), "contact");
        assertFalse(text.contains("Error"), text);
        assertTrue(text.contains("Goodbye!"));

        String stored = Files.readString(dir.resolve("data").resolve("users.csv"));
        assertTrue(stored.contains("ali@mail.uz"));
        assertFalse(stored.contains("secret1"), "the password must not be stored");
    }

    @Test
    void missingDataFileIsReportedAndSessionContinues() throws IOException {
        Files.delete(dir.resolve("data").resolve("footwear.csv"));
        String text = session("list\nhelp\nexit\n");
        assertTrue(text.contains("Error: Cannot get the data: Data file not found"));
        assertTrue(text.contains("Goodbye!"));
    }

    @Test
    void missingSettingsFileFails() throws IOException {
        Files.delete(dir.resolve("app.properties"));
        ConfigException e = assertThrows(ConfigException.class, () -> config("").init());
        assertTrue(e.getMessage().contains("not found"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"app.name", "app.version", "app.date", "developer.name", "developer.email", "developer.phone",
            "dao.type", "data.dir", "data.clothing", "data.footwear", "data.users", "view.type"})
    void missingSettingFails(String key) throws IOException {
        String withoutKey = SETTINGS.lines()
                .filter(line -> !line.startsWith(key + "="))
                .reduce("", (all, line) -> all + line + "\n");
        Files.writeString(dir.resolve("app.properties"), withoutKey);
        ConfigException e = assertThrows(ConfigException.class, () -> config("").init());
        assertTrue(e.getMessage().contains(key), e.getMessage());
    }

    @Test
    void unsupportedImplementationsFail() throws IOException {
        Files.writeString(dir.resolve("app.properties"), SETTINGS.replace("dao.type=csv", "dao.type=sql"));
        assertThrows(ConfigException.class, () -> config("").init());
    }

    @Test
    void unsupportedViewFails() throws IOException {
        Files.writeString(dir.resolve("app.properties"), SETTINGS.replace("view.type=console", "view.type=window"));
        assertThrows(ConfigException.class, () -> config("").init());
    }

    @Test
    void initTwiceIsRejected() {
        config("").init();
        assertThrows(IllegalStateException.class, () -> config("").init());
    }
}
