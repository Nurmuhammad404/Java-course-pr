package com.warehouse.controller;

import com.warehouse.entity.User;
import com.warehouse.i18n.Text;
import com.warehouse.service.ServiceException;
import com.warehouse.service.ServiceFactory;

/**
 * {@code signin}: signs in a registered user.
 */
final class SignInCommand implements Command {

    @Override
    public String getName() {
        return "signin";
    }

    @Override
    public String getUsage() {
        return "signin email=... password=...";
    }

    @Override
    public String getDescription() {
        return "Sign in to your account.";
    }

    @Override
    public Response execute(CommandLine line) throws CommandException, ServiceException {
        User user = ServiceFactory.getUserService().signIn(line.required("email"), line.required("password"));
        return Response.success(Text.WELCOME.get(user.name()));
    }
}
