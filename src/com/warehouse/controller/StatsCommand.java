package com.warehouse.controller;

import com.warehouse.service.ServiceException;
import com.warehouse.service.ServiceFactory;

/**
 * {@code stats}: shows how many products, items and what value the warehouse holds.
 */
final class StatsCommand implements Command {

    @Override
    public String getName() {
        return "stats";
    }

    @Override
    public String getUsage() {
        return "stats";
    }

    @Override
    public String getDescription() {
        return "Show the number of products, items in stock and their value per category.";
    }

    @Override
    public Response execute(CommandLine line) throws CommandException, ServiceException {
        requireNoOptions(line);
        return Response.success(ProductFormatter.formatSummary(ServiceFactory.getInstance().summarize()));
    }
}
