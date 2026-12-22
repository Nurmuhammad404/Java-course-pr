package com.warehouse.controller;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Splits the text of a request into the command name and its options.
 * <p>
 * Format: {@code command key=value key2="value with spaces"}. A value that contains spaces must be
 * written in double quotes.
 */
final class RequestParser {

    private static final char QUOTE = '"';
    private static final char SEPARATOR = '=';

    private RequestParser() {
    }

    /**
     * @param text the text of the request
     * @return the parsed command line
     * @throws CommandException if the text is empty or does not follow the format
     */
    static CommandLine parse(String text) throws CommandException {
        List<String> tokens = split(text);
        if (tokens.isEmpty()) {
            throw new CommandException("Please enter a command. Type 'help' to see the list of commands.");
        }
        String name = tokens.get(0).toLowerCase(Locale.ROOT);
        Map<String, String> options = new LinkedHashMap<>();
        for (String token : tokens.subList(1, tokens.size())) {
            int separator = token.indexOf(SEPARATOR);
            if (separator <= 0) {
                throw new CommandException("'" + token + "' is not understood. Use the form key=value, e.g. brand=Nike");
            }
            String key = token.substring(0, separator).trim().toLowerCase(Locale.ROOT);
            String value = token.substring(separator + 1).trim();
            if (value.isEmpty()) {
                throw new CommandException("Parameter '" + key + "' has no value");
            }
            if (options.put(key, value) != null) {
                throw new CommandException("Parameter '" + key + "' is used more than once");
            }
        }
        return new CommandLine(name, options);
    }

    /**
     * Splits the text at spaces, except spaces inside double quotes. The quotes are removed.
     */
    private static List<String> split(String text) throws CommandException {
        List<String> tokens = new ArrayList<>();
        StringBuilder current = new StringBuilder();
        boolean inQuotes = false;
        boolean hasToken = false;
        for (char c : text.toCharArray()) {
            if (c == QUOTE) {
                inQuotes = !inQuotes;
                hasToken = true;
            } else if (Character.isWhitespace(c) && !inQuotes) {
                if (hasToken) {
                    tokens.add(current.toString());
                    current.setLength(0);
                    hasToken = false;
                }
            } else {
                current.append(c);
                hasToken = true;
            }
        }
        if (inQuotes) {
            throw new CommandException("A quotation mark is not closed");
        }
        if (hasToken) {
            tokens.add(current.toString());
        }
        return tokens;
    }
}
