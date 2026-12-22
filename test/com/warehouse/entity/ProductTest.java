package com.warehouse.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductTest {

    private static Clothing clothing(String id, String name, double price, int quantity) {
        return new Clothing(id, name, "Nike", "Black", Gender.MEN, "Cotton", price, quantity,
                "T-Shirt", ClothingSize.M);
    }

    @Test
    void totalValueIsPriceTimesQuantity() {
        assertEquals(30.0, clothing("C1", "Shirt", 10.0, 3).getTotalValue(), 0.001);
    }

    @Test
    void totalValueIsZeroWhenOutOfStock() {
        assertEquals(0.0, clothing("C1", "Shirt", 10.0, 0).getTotalValue(), 0.001);
    }

    @Test
    void textValuesAreTrimmed() {
        Product product = clothing("  C1 ", " Shirt ", 10.0, 1);
        assertEquals("C1", product.getId());
        assertEquals("Shirt", product.getName());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankIdIsRejected(String id) {
        assertThrows(IllegalArgumentException.class, () -> clothing(id, "Shirt", 10.0, 1));
    }

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -5.0, Double.NaN, Double.POSITIVE_INFINITY})
    void invalidPriceIsRejected(double price) {
        assertThrows(IllegalArgumentException.class, () -> clothing("C1", "Shirt", price, 1));
    }

    @Test
    void negativeQuantityIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> clothing("C1", "Shirt", 10.0, -1));
    }

    @Test
    void missingGenderIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Clothing("C1", "Shirt", "Nike",
                "Black", null, "Cotton", 10.0, 1, "T-Shirt", ClothingSize.M));
    }

    @Test
    void equalProductsHaveEqualHashCodes() {
        Product first = clothing("C1", "Shirt", 10.0, 1);
        Product second = clothing("C1", "Shirt", 10.0, 1);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
    }

    @Test
    void productsWithDifferentValuesAreNotEqual() {
        assertNotEquals(clothing("C1", "Shirt", 10.0, 1), clothing("C1", "Shirt", 10.0, 2));
    }

    @Test
    void clothingAndFootwearWithSameCommonValuesAreNotEqual() {
        Product shirt = clothing("X1", "Item", 10.0, 1);
        Product shoes = new Footwear("X1", "Item", "Nike", "Black", Gender.MEN, "Cotton", 10.0, 1,
                "T-Shirt", 40);
        assertNotEquals(shirt, shoes);
    }

    @Test
    void toStringContainsMainValues() {
        String text = clothing("C1", "Shirt", 10.0, 3).toString();
        assertTrue(text.startsWith("Clothing{"));
        assertTrue(text.contains("id=C1"));
        assertTrue(text.contains("totalValue=30.0"));
    }
}
