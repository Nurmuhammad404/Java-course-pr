package com.warehouse.controller;

/**
 * Used when the user types a command that does not exist. It answers with an error message,
 * so the rest of the code never has to deal with "no command found".
 */
final class WrongCommand implements Command {

    @Override
    public String getName() {
        return "wrong";
    }

    @Override
    public String getUsage() {
        return "";
    }

    @Override
    public String getDescription() {
        return "";
    }

    @Override
    public Response execute(CommandLine line) {
        return Response.failure("Unknown command '" + line.name() + "'. Type 'help' to see the list of commands.");
    }
}
