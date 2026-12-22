package com.warehouse.controller;

/**
 * {@code find}: searches products by one or more parameters.
 */
final class FindCommand extends AbstractSearchCommand {

    @Override
    public String getName() {
        return "find";
    }

    @Override
    public String getUsage() {
        return "find <parameter=value ...> [sort=field] [order=asc|desc]";
    }

    @Override
    public String getDescription() {
        return "Search products. A product is found when it matches all given parameters.";
    }

    @Override
    protected boolean criteriaRequired() {
        return true;
    }
}
