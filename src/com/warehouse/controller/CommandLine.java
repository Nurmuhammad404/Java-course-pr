package com.warehouse.controller;

import java.util.Map;

/**
 * A request after parsing: the command name and its {@code key=value} options.
 *
 * @param name    command name in lower case, e.g. {@code find}
 * @param options options typed after the name; keys are in lower case
 */
public record CommandLine(String name, Map<String, String> options) {

    public CommandLine {
        options = Map.copyOf(options);
    }

    /**
     * @param key name of an option the command cannot work without
     * @return the value of the option
     * @throws CommandException if the user did not give this option
     */
    public String required(String key) throws CommandException {
        String value = options.get(key);
        if (value == null) {
            throw new CommandException("Command '" + name + "' needs the parameter '" + key + "'");
        }
        return value;
    }
}
