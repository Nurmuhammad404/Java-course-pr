package com.warehouse.controller;

import com.warehouse.service.ServiceException;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Default {@link Controller}: parses the request, runs the matching command and turns every
 * problem into a failed response, so the application never crashes because of a bad request.
 */
public class ControllerImpl implements Controller {

    private static final Logger LOG = Logger.getLogger(ControllerImpl.class.getName());

    private final CommandProvider provider = new CommandProvider();

    @Override
    public Response execute(Request request) {
        try {
            CommandLine line = RequestParser.parse(request.text());
            Command command = provider.getCommand(line.name());
            return command.execute(line);
        } catch (CommandException e) {
            // the user typed something wrong
            return Response.failure(e.getMessage());
        } catch (ServiceException e) {
            // the data could not be read; the user may try again later
            LOG.log(Level.WARNING, "Service failed", e);
            return Response.failure("Cannot get the data: " + e.getMessage());
        } catch (RuntimeException e) {
            // a bug; keep the application alive and leave details in the log
            LOG.log(Level.SEVERE, "Unexpected error while running '" + request.text() + "'", e);
            return Response.failure("Something went wrong while running this command. See the log for details.");
        }
    }
}
