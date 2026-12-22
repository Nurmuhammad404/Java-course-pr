package com.warehouse.controller;

import java.util.Collection;
import java.util.function.Supplier;

/**
 * {@code help}: shows the menu with all commands, search parameters and examples.
 */
final class HelpCommand implements Command {

    private static final String INDENT = "  ";

    private final Supplier<Collection<Command>> commands;

    /**
     * @param commands gives the commands to list, so a new command shows up in the menu automatically
     */
    HelpCommand(Supplier<Collection<Command>> commands) {
        this.commands = commands;
    }

    @Override
    public String getName() {
        return "help";
    }

    @Override
    public String getUsage() {
        return "help";
    }

    @Override
    public String getDescription() {
        return "Show this list of commands.";
    }

    @Override
    public Response execute(CommandLine line) throws CommandException {
        requireNoOptions(line);
        String nl = System.lineSeparator();
        StringBuilder text = new StringBuilder("Available commands:").append(nl);
        for (Command command : commands.get()) {
            text.append(INDENT).append(command.getUsage()).append(nl)
                    .append(INDENT).append(INDENT).append(command.getDescription()).append(nl);
        }

        text.append(nl).append("Parameters of find and list (values with spaces go in \"quotes\"):").append(nl);
        for (String parameter : SearchQueryParser.describeParameters()) {
            text.append(INDENT).append(parameter).append(nl);
        }
        text.append(INDENT).append(SearchQueryParser.SORT).append(" - id, name, brand, price, quantity or total")
                .append(nl);
        text.append(INDENT).append(SearchQueryParser.ORDER).append(" - asc (default) or desc").append(nl);

        text.append(nl).append("Examples:").append(nl)
                .append(INDENT).append("find brand=Nike price=50-150").append(nl)
                .append(INDENT).append("find category=footwear size=42 gender=men").append(nl)
                .append(INDENT).append("find name=\"slim fit\"").append(nl)
                .append(INDENT).append("find quantity=-5 sort=quantity").append(nl)
                .append(INDENT).append("list sort=price order=desc");
        return Response.success(text.toString());
    }
}
