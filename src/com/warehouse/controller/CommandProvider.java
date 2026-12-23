package com.warehouse.controller;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Knows all commands and finds the right one by name. The menu shows the commands in the order
 * they are registered here.
 */
final class CommandProvider {

    private final Map<String, Command> commands = new LinkedHashMap<>();
    private final Command wrongCommand = new WrongCommand();

    CommandProvider() {
        register(new FindCommand());
        register(new ListCommand());
        register(new StatsCommand());
        register(new SignUpCommand());
        register(new SignInCommand());
        register(new ProfileCommand());
        register(new SignOutCommand());
        register(new HelpCommand(this::getCommands));
        register(new ExitCommand());
    }

    private void register(Command command) {
        commands.put(command.getName(), command);
    }

    /**
     * @param name command name in lower case
     * @return the command, or a command that reports an error if the name is unknown
     */
    Command getCommand(String name) {
        return commands.getOrDefault(name, wrongCommand);
    }

    /**
     * @return all real commands, in menu order
     */
    Collection<Command> getCommands() {
        return commands.values();
    }
}
