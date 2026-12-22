package com.warehouse.service;

import com.warehouse.criteria.SearchCriteria;
import com.warehouse.criteria.SortField;
import com.warehouse.criteria.SortOrder;
import com.warehouse.entity.Product;

import java.util.List;
import java.util.Optional;

/**
 * Business logic of the warehouse: searching, sorting and summing up the products.
 */
public interface ProductService {

    /**
     * Finds the products that meet the criteria and sorts them.
     * Products with the same value of the sort field are ordered by id.
     *
     * @param criteria conditions of the search; an empty criteria selects every product
     * @param field    the property to sort by
     * @param order    ascending or descending
     * @return the matching products in the requested order, or an empty list
     * @throws ServiceException if an argument is missing or the data cannot be read
     */
    List<Product> search(SearchCriteria criteria, SortField field, SortOrder order) throws ServiceException;

    /**
     * @param id product id, case is ignored
     * @return the product, or an empty Optional if there is no such product
     * @throws ServiceException if the id is blank or the data cannot be read
     */
    Optional<Product> findById(String id) throws ServiceException;

    /**
     * @return totals of the whole inventory and of every category
     * @throws ServiceException if the data cannot be read
     */
    InventorySummary summarize() throws ServiceException;
}
