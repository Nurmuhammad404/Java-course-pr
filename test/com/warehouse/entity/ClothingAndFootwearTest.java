package com.warehouse.entity;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ClothingAndFootwearTest {

    private static Footwear footwear(String type, int shoeSize) {
        return new Footwear("F1", "Runner", "Adidas", "Red", Gender.UNISEX, "Mesh", 80.0, 4,
                type, shoeSize);
    }

    @Test
    void clothingKnowsItsCategoryAndSize() {
        Clothing jacket = new Clothing("C1", "Jacket", "Zara", "Green", Gender.WOMEN, "Nylon",
                99.0, 2, "Jacket", ClothingSize.XL);
        assertEquals(Category.CLOTHING, jacket.getCategory());
        assertEquals("XL", jacket.getSizeLabel());
        assertEquals("Jacket", jacket.getType());
    }

    @Test
    void clothingWithoutSizeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Clothing("C1", "Jacket", "Zara",
                "Green", Gender.WOMEN, "Nylon", 99.0, 2, "Jacket", null));
    }

    @Test
    void clothingWithBlankTypeIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Clothing("C1", "Jacket", "Zara",
                "Green", Gender.WOMEN, "Nylon", 99.0, 2, " ", ClothingSize.M));
    }

    @Test
    void footwearKnowsItsCategoryAndSize() {
        Footwear shoes = footwear("Sneakers", 43);
        assertEquals(Category.FOOTWEAR, shoes.getCategory());
        assertEquals("43", shoes.getSizeLabel());
        assertEquals(43, shoes.getShoeSize());
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, 0, 15, 53, 100})
    void footwearWithImpossibleSizeIsRejected(int size) {
        assertThrows(IllegalArgumentException.class, () -> footwear("Sneakers", size));
    }

    @ParameterizedTest
    @ValueSource(ints = {Footwear.MIN_SHOE_SIZE, 42, Footwear.MAX_SHOE_SIZE})
    void footwearSizeBoundariesAreAccepted(int size) {
        assertEquals(size, footwear("Sneakers", size).getShoeSize());
    }

    @Test
    void parseEnumsIgnoringCase() {
        assertEquals(Gender.WOMEN, Gender.parse(" women "));
        assertEquals(Category.CLOTHING, Category.parse("Clothes"));
        assertEquals(Category.FOOTWEAR, Category.parse("SHOES"));
        assertEquals(ClothingSize.XXL, ClothingSize.parse("xxl"));
    }

    @Test
    void parseEnumsWithUnknownValueFails() {
        assertThrows(IllegalArgumentException.class, () -> Gender.parse("robot"));
        assertThrows(IllegalArgumentException.class, () -> Gender.parse(null));
        assertThrows(IllegalArgumentException.class, () -> Category.parse("hats"));
        assertThrows(IllegalArgumentException.class, () -> ClothingSize.parse("XXXL"));
    }
}
