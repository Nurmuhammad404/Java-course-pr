package com.warehouse.controller;

import com.warehouse.criteria.SearchCriteria;
import com.warehouse.criteria.SortField;
import com.warehouse.criteria.SortOrder;

/**
 * What the user asked for in a {@code find} or {@code list} command: what to search and how to sort.
 *
 * @param criteria the search conditions
 * @param field    the property to sort by
 * @param order    ascending or descending
 */
record SearchQuery(SearchCriteria criteria, SortField field, SortOrder order) {
}
