package com.warehouse.controller;

import com.warehouse.entity.Product;
import com.warehouse.service.ProductService;
import com.warehouse.service.ServiceException;
import com.warehouse.service.ServiceFactory;

import java.util.List;

/**
 * Common part of {@code find} and {@code list}: read the search parameters, ask the service,
 * format the result. The two commands differ only in whether a search parameter is required.
 */
abstract class AbstractSearchCommand implements Command {

    /**
     * @return {@code true} if the user must give at least one search parameter
     */
    protected abstract boolean criteriaRequired();

    @Override
    public Response execute(CommandLine line) throws CommandException, ServiceException {
        SearchQuery query = SearchQueryParser.parse(line.options());
        if (criteriaRequired() && query.criteria().isEmpty()) {
            throw new CommandException("Command '" + getName() + "' needs at least one search parameter, "
                    + "e.g. " + getName() + " brand=Nike. Use 'list' to see all products.");
        }
        ProductService service = ServiceFactory.getInstance();
        List<Product> products = service.search(query.criteria(), query.field(), query.order());
        return Response.success(ProductFormatter.formatProducts(products));
    }
}
