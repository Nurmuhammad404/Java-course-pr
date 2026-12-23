package com.warehouse.controller;

import com.warehouse.i18n.Text;
import com.warehouse.service.ServiceException;
import com.warehouse.service.ServiceFactory;

/**
 * {@code signout}: signs out the current user.
 */
final class SignOutCommand implements Command {

    @Override
    public String getName() {
        return "signout";
    }

    @Override
    public String getUsage() {
        return "signout";
    }

    @Override
    public String getDescription() {
        return "Sign out of your account.";
    }

    @Override
    public Response execute(CommandLine line) throws CommandException, ServiceException {
        requireNoOptions(line);
        ServiceFactory.getUserService().signOut();
        return Response.success(Text.SIGNED_OUT.get());
    }
}
