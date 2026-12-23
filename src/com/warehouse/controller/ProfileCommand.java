package com.warehouse.controller;

import com.warehouse.i18n.Text;
import com.warehouse.service.ServiceException;
import com.warehouse.service.ServiceFactory;

/**
 * {@code profile}: shows the information of the signed-in user.
 */
final class ProfileCommand implements Command {

    @Override
    public String getName() {
        return "profile";
    }

    @Override
    public String getUsage() {
        return "profile";
    }

    @Override
    public String getDescription() {
        return "Show your name, email and phone number.";
    }

    @Override
    public Response execute(CommandLine line) throws CommandException, ServiceException {
        requireNoOptions(line);
        return ServiceFactory.getUserService().getCurrentUser()
                .map(user -> Response.success(String.join(System.lineSeparator(),
                        Text.PERSON_NAME.get() + ": " + user.name(),
                        Text.EMAIL.get() + ": " + user.email(),
                        Text.PHONE.get() + ": " + user.phone())))
                .orElseGet(() -> Response.failure(Text.SIGN_IN_FIRST.get()));
    }
}
