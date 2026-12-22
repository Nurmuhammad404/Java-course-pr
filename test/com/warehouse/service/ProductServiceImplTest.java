package com.warehouse.service;

import com.warehouse.TestData;
import com.warehouse.criteria.Range;
import com.warehouse.criteria.SearchCriteria;
import com.warehouse.criteria.SortField;
import com.warehouse.criteria.SortOrder;
import com.warehouse.dao.DaoException;
import com.warehouse.dao.ProductDao;
import com.warehouse.entity.Category;
import com.warehouse.entity.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the service with a fake DAO, so no files are needed.
 */
class ProductServiceImplTest {

    /** A DAO that works on the sample products of the tests. */
    private final ProductDao fakeDao = criteria -> TestData.all().stream()
            .filter(criteria::matches)
            .collect(Collectors.toList());

    private final ProductService service = new ProductServiceImpl(fakeDao);

    private static List<String> ids(List<Product> products) {
        return products.stream().map(Product::getId).collect(Collectors.toList());
    }

    @Test
    void searchSortsAscending() throws ServiceException {
        List<Product> result = service.search(new SearchCriteria(), SortField.PRICE, SortOrder.ASC);
        assertEquals(List.of("C002", "C003", "C001", "F001", "F002"), ids(result));
    }

    @Test
    void searchSortsDescending() throws ServiceException {
        List<Product> result = service.search(new SearchCriteria(), SortField.PRICE, SortOrder.DESC);
        assertEquals(List.of("F002", "F001", "C001", "C003", "C002"), ids(result));
    }

    @Test
    void sameValuesAreOrderedById() throws ServiceException {
        // brand "Nike" is used by C003 and F001 only; sorting all by brand must put them in id order
        List<Product> result = service.search(new SearchCriteria().brand("Nike"), SortField.BRAND, SortOrder.DESC);
        assertEquals(List.of("C003", "F001"), ids(result));
    }

    @Test
    void searchAppliesCriteria() throws ServiceException {
        SearchCriteria criteria = new SearchCriteria().category(Category.CLOTHING).priceIn(Range.parse("60-"));
        List<Product> result = service.search(criteria, SortField.ID, SortOrder.ASC);
        assertEquals(List.of("C001", "C003"), ids(result));
    }

    @Test
    void searchWithoutMatchesReturnsEmptyList() throws ServiceException {
        List<Product> result = service.search(new SearchCriteria().brand("Nobody"), SortField.ID, SortOrder.ASC);
        assertTrue(result.isEmpty());
    }

    @Test
    void missingArgumentsAreRejected() {
        assertThrows(ServiceException.class, () -> service.search(null, SortField.ID, SortOrder.ASC));
        assertThrows(ServiceException.class, () -> service.search(new SearchCriteria(), null, SortOrder.ASC));
        assertThrows(ServiceException.class, () -> service.search(new SearchCriteria(), SortField.ID, null));
    }

    @Test
    void findByIdReturnsProduct() throws ServiceException {
        Optional<Product> product = service.findById("f001");
        assertTrue(product.isPresent());
        assertSame(TestData.SNEAKERS, product.get());
    }

    @Test
    void findByIdReturnsEmptyOptionalForUnknownId() throws ServiceException {
        assertTrue(service.findById("X999").isEmpty());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  "})
    void findByIdRejectsBlankId(String id) {
        assertThrows(ServiceException.class, () -> service.findById(id));
    }

    @Test
    void summaryHasTotalsPerCategory() throws ServiceException {
        InventorySummary summary = service.summarize();

        InventorySummary.CategoryStats clothing = summary.byCategory().get(Category.CLOTHING);
        assertEquals(3, clothing.products());
        assertEquals(15, clothing.units());
        assertEquals(89.90 * 12 + 59.00 * 3, clothing.value(), 0.001);

        InventorySummary.CategoryStats footwear = summary.byCategory().get(Category.FOOTWEAR);
        assertEquals(2, footwear.products());
        assertEquals(13, footwear.units());

        assertEquals(5, summary.totalProducts());
        assertEquals(28, summary.totalUnits());
        assertEquals(clothing.value() + footwear.value(), summary.totalValue(), 0.001);
    }

    @Test
    void summaryOfEmptyInventoryHasZeros() throws ServiceException {
        ProductService emptyService = new ProductServiceImpl(criteria -> List.of());
        InventorySummary summary = emptyService.summarize();
        assertEquals(0, summary.totalProducts());
        assertEquals(0.0, summary.totalValue(), 0.0);
        assertEquals(Category.values().length, summary.byCategory().size());
    }

    @Test
    void daoFailureBecomesServiceException() {
        ProductService failing = new ProductServiceImpl(criteria -> {
            throw new DaoException("disk is broken");
        });
        ServiceException e = assertThrows(ServiceException.class,
                () -> failing.search(new SearchCriteria(), SortField.ID, SortOrder.ASC));
        assertEquals("disk is broken", e.getMessage());
        assertTrue(e.getCause() instanceof DaoException);
        assertThrows(ServiceException.class, () -> failing.findById("C1"));
        assertThrows(ServiceException.class, failing::summarize);
    }

    @Test
    void nullDaoIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ProductServiceImpl(null));
    }
}
