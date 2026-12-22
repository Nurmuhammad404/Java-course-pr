package com.warehouse.controller;

import com.warehouse.service.ServiceException;

/**
 * One action the user can ask for, such as {@code find} or {@code exit} (command pattern).
 * To add a new action, write a new command class and register it in {@link CommandProvider}.
 */
public interface Command {

    /**
     * @return the word the user types to run this command, in lower case
     */
    String getName();

    /**
     * @return how to type this command, e.g. {@code find <parameter=value ...>}
     */
    String getUsage();

    /**
     * @return one sentence about what the command does
     */
    String getDescription();

    /**
     * Runs the command.
     *
     * @param line the parsed request
     * @return the result for the user
     * @throws CommandException if the options typed by the user are not valid
     * @throws ServiceException if the service layer fails
     */
    Response execute(CommandLine line) throws CommandException, ServiceException;

    /**
     * Helper for commands that take no parameters.
     *
     * @param line the parsed request
     * @throws CommandException if the user typed parameters anyway
     */
    default void requireNoOptions(CommandLine line) throws CommandException {
        if (!line.options().isEmpty()) {
            throw new CommandException("Command '" + getName() + "' has no parameters");
        }
    }
}
