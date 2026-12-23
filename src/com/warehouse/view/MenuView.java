package com.warehouse.view;

import com.warehouse.controller.Controller;
import com.warehouse.controller.Request;
import com.warehouse.controller.Response;
import com.warehouse.i18n.Language;
import com.warehouse.i18n.Text;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Easy interface: the user chooses numbers in menus and answers questions. Chosen with
 * {@code view.type=menu} in the settings.
 * <p>
 * The menus only build a request, for example {@code find id="C001"}, and send it to the
 * controller. All the work is done in the lower layers.
 */
public class MenuView extends AbstractConsoleView {

    private static final char QUOTE = '"';

    /** Nothing is added to the request: products of every category are shown. */
    private static final String ANY_CATEGORY = "";

    /**
     * @param input  where the user's answers come from, e.g. {@code System.in}
     * @param output where everything is printed, e.g. {@code System.out}
     * @param info   data for the banner and the contact page
     */
    public MenuView(InputStream input, PrintStream output, AppInfo info) {
        super(input, output, info);
    }

    @Override
    protected void run(Controller controller) {
        // sign in -> main menu -> sign out -> sign in ... until the user chooses "Exit"
        boolean running = true;
        while (running) {
            running = showStartMenu(controller) && showMainMenu(controller);
        }
        send(controller, "exit", Map.of());
    }

    /**
     * @return {@code true} if the user signed in, {@code false} if they want to exit
     */
    private boolean showStartMenu(Controller controller) {
        while (true) {
            switch (choose(Text.START_MENU, Text.EXIT, Text.SIGN_IN, Text.SIGN_UP, Text.LANGUAGE)) {
                case 1 -> {
                    if (signIn(controller)) {
                        return true;
                    }
                }
                case 2 -> {
                    if (signUp(controller)) {
                        return true;
                    }
                }
                case 3 -> showLanguages();
                default -> {
                    return false;
                }
            }
        }
    }

    /**
     * @return {@code true} if the user signed out, {@code false} if they want to exit
     */
    private boolean showMainMenu(Controller controller) {
        while (true) {
            switch (choose(Text.MAIN_MENU, Text.EXIT,
                    Text.PROFILE, Text.PRODUCTS, Text.CONTACT, Text.LANGUAGE, Text.SIGN_OUT)) {
                case 1 -> send(controller, "profile", Map.of());
                case 2 -> showProductsMenu(controller);
                case 3 -> showContact();
                case 4 -> showLanguages();
                case 5 -> {
                    send(controller, "signout", Map.of());
                    return true;
                }
                default -> {
                    return false;
                }
            }
        }
    }

    private boolean signIn(Controller controller) {
        Map<String, String> options = new LinkedHashMap<>();
        options.put("email", askRequired(Text.ASK_EMAIL));
        options.put("password", askRequired(Text.ASK_PASSWORD));
        return send(controller, "signin", options);
    }

    private boolean signUp(Controller controller) {
        Map<String, String> options = new LinkedHashMap<>();
        options.put("name", askRequired(Text.ASK_NAME));
        options.put("email", askRequired(Text.ASK_EMAIL));
        options.put("phone", askRequired(Text.ASK_PHONE));
        options.put("password", askRequired(Text.ASK_NEW_PASSWORD));
        return send(controller, "signup", options);
    }

    private void showContact() {
        print(Text.PERSON_NAME.get() + ": " + getInfo().developerName());
        print(Text.EMAIL.get() + ": " + getInfo().developerEmail());
        print(Text.PHONE.get() + ": " + getInfo().developerPhone());
        print("");
    }

    private void showLanguages() {
        Language[] languages = Language.values();
        String[] labels = new String[languages.length];
        for (int i = 0; i < languages.length; i++) {
            labels[i] = languages[i].getLabel();
        }
        int choice = choose(Text.LANGUAGE.get(), Text.BACK.get(), labels);
        if (choice > 0) {
            Language.setCurrent(languages[choice - 1]);
            print(Text.LANGUAGE_CHANGED.get());
            print("");
        }
    }

    private void showProductsMenu(Controller controller) {
        while (true) {
            switch (choose(Text.PRODUCTS, Text.BACK,
                    Text.CLOTHES, Text.FOOTWEAR, Text.ALL_PRODUCTS, Text.STATISTICS)) {
                case 1 -> showCategory(controller, Text.CLOTHES, "clothing");
                case 2 -> showCategory(controller, Text.FOOTWEAR, "footwear");
                case 3 -> showCategory(controller, Text.ALL_PRODUCTS, ANY_CATEGORY);
                case 4 -> send(controller, "stats", Map.of());
                default -> {
                    return;
                }
            }
        }
    }

    private void showCategory(Controller controller, Text title, String category) {
        while (true) {
            Map<String, String> options = new LinkedHashMap<>();
            addIfPresent(options, "category", category);
            switch (choose(title, Text.BACK, Text.SHOW_ALL, Text.SEARCH, Text.FIND_BY_ID)) {
                case 1 -> showSorted(controller, options);
                case 2 -> search(controller, options);
                case 3 -> {
                    options.put("id", askRequired(Text.ASK_ID));
                    send(controller, "find", options);
                }
                default -> {
                    return;
                }
            }
        }
    }

    private void showSorted(Controller controller, Map<String, String> options) {
        int choice = choose(Text.SORT_BY, Text.BACK,
                Text.NAME, Text.BRAND, Text.CHEAPEST_FIRST, Text.EXPENSIVE_FIRST, Text.QUANTITY);
        switch (choice) {
            case 1 -> options.put("sort", "name");
            case 2 -> options.put("sort", "brand");
            case 3 -> options.put("sort", "price");
            case 4 -> {
                options.put("sort", "price");
                options.put("order", "desc");
            }
            case 5 -> options.put("sort", "quantity");
            default -> {
                return;
            }
        }
        send(controller, "list", options);
    }

    private void search(Controller controller, Map<String, String> options) {
        print(Text.SKIP_HINT.get());
        addIfPresent(options, "name", ask(Text.ASK_PRODUCT_NAME));
        addIfPresent(options, "brand", ask(Text.ASK_BRAND));
        addIfPresent(options, "color", ask(Text.ASK_COLOR));
        addIfPresent(options, "gender", ask(Text.ASK_GENDER));
        addIfPresent(options, "size", ask(Text.ASK_SIZE));
        addIfPresent(options, "price", ask(Text.ASK_PRICE));
        // "list" also works when every question was skipped: then it shows everything
        send(controller, "list", options);
    }

    private static void addIfPresent(Map<String, String> options, String key, String value) {
        if (!value.isEmpty()) {
            options.put(key, value);
        }
    }

    /**
     * Sends a request such as {@code find id="C001"} and prints the answer.
     *
     * @return {@code true} if the request was carried out
     */
    private boolean send(Controller controller, String command, Map<String, String> options) {
        StringBuilder text = new StringBuilder(command);
        options.forEach((key, value) -> text.append(' ').append(key).append('=')
                .append(QUOTE).append(value).append(QUOTE));
        print("");
        Response response = controller.execute(new Request(text.toString()));
        printResponse(response);
        return response.ok();
    }

    /** Asks a question; the answer may be empty. */
    private String ask(Text question) {
        while (true) {
            String answer = readLine(question.get());
            if (answer.indexOf(QUOTE) < 0) {
                return answer;
            }
            printError(Text.NO_QUOTES.get());
        }
    }

    /** Asks a question until there is an answer. */
    private String askRequired(Text question) {
        while (true) {
            String answer = ask(question);
            if (!answer.isEmpty()) {
                return answer;
            }
            printError(Text.VALUE_REQUIRED.get());
        }
    }

    private int choose(Text title, Text zero, Text... items) {
        String[] labels = new String[items.length];
        for (int i = 0; i < items.length; i++) {
            labels[i] = items[i].get();
        }
        return choose(title.get(), zero.get(), labels);
    }

    /**
     * Shows a menu and asks until the user types one of its numbers.
     *
     * @param title title of the menu
     * @param zero  text of the item 0 (back or exit)
     * @param items texts of the items 1, 2, 3, ...
     * @return the chosen number
     */
    private int choose(String title, String zero, String[] items) {
        print("--- " + title + " ---");
        for (int i = 0; i < items.length; i++) {
            print("  " + (i + 1) + ". " + items[i]);
        }
        print("  0. " + zero);
        while (true) {
            String answer = readLine(Text.CHOOSE.get());
            // one digit is enough: no menu has more than nine items
            if (answer.matches("[0-9]") && Integer.parseInt(answer) <= items.length) {
                return Integer.parseInt(answer);
            }
            printError(Text.WRONG_CHOICE.get(items.length));
        }
    }
}
