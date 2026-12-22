package com.warehouse.criteria;

import com.warehouse.TestData;
import com.warehouse.entity.Product;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class SortFieldTest {

    private static List<String> sortedIds(SortField field) {
        List<Product> products = new ArrayList<>(TestData.all());
        products.sort(field.getComparator());
        return products.stream().map(Product::getId).collect(Collectors.toList());
    }

    @Test
    void sortByPrice() {
        assertEquals(List.of("C002", "C003", "C001", "F001", "F002"), sortedIds(SortField.PRICE));
    }

    @Test
    void sortByQuantity() {
        assertEquals(List.of("C003", "C002", "F002", "F001", "C001"), sortedIds(SortField.QUANTITY));
    }

    @Test
    void sortByNameIgnoresCase() {
        assertEquals(List.of("F001", "C001", "C003", "C002", "F002"), sortedIds(SortField.NAME));
    }

    @Test
    void sortByTotalValue() {
        // totals: C001 1078.8, C002 177, C003 0, F001 1039.92, F002 795
        assertEquals(List.of("C003", "C002", "F002", "F001", "C001"), sortedIds(SortField.TOTAL));
    }

    @Test
    void parseFieldAndOrder() {
        assertEquals(SortField.PRICE, SortField.parse(" Price "));
        assertEquals(SortOrder.DESC, SortOrder.parse("DESC"));
    }

    @Test
    void parseUnknownValuesFails() {
        assertThrows(IllegalArgumentException.class, () -> SortField.parse("weight"));
        assertThrows(IllegalArgumentException.class, () -> SortField.parse(null));
        assertThrows(IllegalArgumentException.class, () -> SortOrder.parse("up"));
    }
}
