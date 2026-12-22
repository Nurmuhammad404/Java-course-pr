package com.warehouse.dao;

import com.warehouse.criteria.SearchCriteria;
import com.warehouse.entity.Product;

import java.util.List;

/**
 * Gives the upper layers access to the stored products. How and where the products are stored
 * (CSV files, a database, ...) is hidden behind this interface.
 */
public interface ProductDao {

    /**
     * Finds the products that meet the criteria.
     *
     * @param criteria conditions of the search; an empty criteria returns every product
     * @return the matching products in storage order, or an empty list if there are none
     * @throws DaoException if the data cannot be read
     */
    List<Product> find(SearchCriteria criteria) throws DaoException;
}
