package com.warehouse.service;

import com.warehouse.criteria.SearchCriteria;
import com.warehouse.criteria.SortField;
import com.warehouse.criteria.SortOrder;
import com.warehouse.dao.DaoException;
import com.warehouse.dao.ProductDao;
import com.warehouse.entity.Category;
import com.warehouse.entity.Product;

import java.util.Comparator;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Default {@link ProductService}. It gets the data from a {@link ProductDao} and knows nothing
 * about how the DAO stores it.
 */
public class ProductServiceImpl implements ProductService {

    private final ProductDao dao;

    /**
     * @param dao the data layer to use, not null
     */
    public ProductServiceImpl(ProductDao dao) {
        if (dao == null) {
            throw new IllegalArgumentException("DAO must not be null");
        }
        this.dao = dao;
    }

    @Override
    public List<Product> search(SearchCriteria criteria, SortField field, SortOrder order)
            throws ServiceException {
        if (criteria == null || field == null || order == null) {
            throw new ServiceException("Search criteria, sort field and sort order are required");
        }
        Comparator<Product> comparator = field.getComparator();
        if (order == SortOrder.DESC) {
            comparator = comparator.reversed();
        }
        // same values are ordered by id, so the result is always the same
        comparator = comparator.thenComparing(SortField.ID.getComparator());

        return load(criteria).stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Product> findById(String id) throws ServiceException {
        if (id == null || id.isBlank()) {
            throw new ServiceException("Product id must not be empty");
        }
        return load(new SearchCriteria().id(id)).stream().findFirst();
    }

    @Override
    public InventorySummary summarize() throws ServiceException {
        Map<Category, List<Product>> grouped = load(new SearchCriteria()).stream()
                .collect(Collectors.groupingBy(Product::getCategory,
                        () -> new EnumMap<>(Category.class), Collectors.toList()));

        Map<Category, InventorySummary.CategoryStats> stats = new EnumMap<>(Category.class);
        for (Category category : Category.values()) {
            List<Product> products = grouped.getOrDefault(category, List.of());
            stats.put(category, new InventorySummary.CategoryStats(
                    products.size(),
                    products.stream().mapToInt(Product::getQuantity).sum(),
                    products.stream().mapToDouble(Product::getTotalValue).sum()));
        }
        return new InventorySummary(stats);
    }

    private List<Product> load(SearchCriteria criteria) throws ServiceException {
        try {
            return dao.find(criteria);
        } catch (DaoException e) {
            throw new ServiceException(e.getMessage(), e);
        }
    }
}
