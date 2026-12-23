package com.warehouse.controller;

import com.warehouse.i18n.Text;
import com.warehouse.service.ServiceException;
import com.warehouse.service.UserException;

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
        } catch (UserException e) {
            // sign up or sign in was refused; tell the user why
            return Response.failure(textOf(e.getReason()).get());
        } catch (ServiceException e) {
            // the data could not be read; the user may try again later
            LOG.log(Level.WARNING, "Service failed", e);
            return Response.failure(Text.NO_DATA.get(e.getMessage()));
        } catch (RuntimeException e) {
            // a bug; keep the application alive. The request is not logged: it may contain a password
            LOG.log(Level.SEVERE, "Unexpected error while running a command", e);
            return Response.failure(Text.UNEXPECTED.get());
        }
    }

    private static Text textOf(UserException.Reason reason) {
        return switch (reason) {
            case BAD_NAME -> Text.BAD_NAME;
            case BAD_EMAIL -> Text.BAD_EMAIL;
            case BAD_PHONE -> Text.BAD_PHONE;
            case SHORT_PASSWORD -> Text.SHORT_PASSWORD;
            case EMAIL_TAKEN -> Text.EMAIL_TAKEN;
            case WRONG_LOGIN -> Text.WRONG_LOGIN;
        };
    }
}
