package com.warehouse.controller;

import com.warehouse.i18n.Text;

/**
 * {@code exit}: asks the application to stop.
 */
final class ExitCommand implements Command {

    @Override
    public String getName() {
        return "exit";
    }

    @Override
    public String getUsage() {
        return "exit";
    }

    @Override
    public String getDescription() {
        return "Close the application.";
    }

    @Override
    public Response execute(CommandLine line) throws CommandException {
        requireNoOptions(line);
        return Response.goodbye(Text.GOODBYE.get());
    }
}
