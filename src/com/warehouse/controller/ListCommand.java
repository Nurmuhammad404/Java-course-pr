package com.warehouse.controller;

/**
 * {@code list}: shows all products in the chosen order. Search parameters can narrow the list.
 */
final class ListCommand extends AbstractSearchCommand {

    @Override
    public String getName() {
        return "list";
    }

    @Override
    public String getUsage() {
        return "list [sort=field] [order=asc|desc] [parameter=value ...]";
    }

    @Override
    public String getDescription() {
        return "Show all products. Sort fields: id, name, brand, price, quantity, total.";
    }

    @Override
    protected boolean criteriaRequired() {
        return false;
    }
}
