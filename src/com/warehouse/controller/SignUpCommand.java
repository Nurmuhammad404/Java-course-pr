package com.warehouse.controller;

import com.warehouse.entity.User;
import com.warehouse.i18n.Text;
import com.warehouse.service.ServiceException;
import com.warehouse.service.ServiceFactory;

/**
 * {@code signup}: registers a new user and signs them in.
 */
final class SignUpCommand implements Command {

    @Override
    public String getName() {
        return "signup";
    }

    @Override
    public String getUsage() {
        return "signup name=... email=... phone=... password=...";
    }

    @Override
    public String getDescription() {
        return "Create an account and sign in.";
    }

    @Override
    public Response execute(CommandLine line) throws CommandException, ServiceException {
        User user = ServiceFactory.getUserService().signUp(line.required("name"), line.required("email"),
                line.required("phone"), line.required("password"));
        return Response.success(Text.WELCOME.get(user.name()));
    }
}
