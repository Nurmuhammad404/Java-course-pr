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
}
