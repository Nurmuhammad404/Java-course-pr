package com.warehouse.dao;

import com.warehouse.entity.Category;
import com.warehouse.entity.Clothing;
import com.warehouse.entity.ClothingSize;
import com.warehouse.entity.Footwear;
import com.warehouse.entity.Gender;
import com.warehouse.entity.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CsvSourceTest {

    private final ProductSource clothing = new ClothingCsvSource("clothing.csv");
    private final ProductSource footwear = new FootwearCsvSource("footwear.csv");

    @Test
    void parsesClothingLine() {
        Product product = clothing.parse("C1;Polo;Lacoste;White;Men;Cotton;89.90;12;Polo;M");
        assertEquals(new Clothing("C1", "Polo", "Lacoste", "White", Gender.MEN, "Cotton", 89.90, 12,
                "Polo", ClothingSize.M), product);
        assertEquals(Category.CLOTHING, product.getCategory());
    }

    @Test
    void parsesFootwearLine() {
        Product product = footwear.parse("F1;Air Max;Nike;White;Men;Leather;129.99;8;Sneakers;42");
        assertEquals(new Footwear("F1", "Air Max", "Nike", "White", Gender.MEN, "Leather", 129.99, 8,
                "Sneakers", 42), product);
    }

    @Test
    void spacesAroundFieldsAreIgnored() {
        Product product = clothing.parse(" C1 ; Polo ; Lacoste ; White ; men ; Cotton ; 89.90 ; 12 ; Polo ; m ");
        assertEquals("C1", product.getId());
        assertEquals("M", product.getSizeLabel());
    }

    @Test
    void fileNameIsKept() {
        assertEquals("clothing.csv", clothing.getFileName());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            "C1;Polo;Lacoste;White;Men;Cotton;89.90;12;Polo",
            "C1;Polo;Lacoste;White;Men;Cotton;89.90;12;Polo;M;extra",
            "C1;Polo;Lacoste;White;Robot;Cotton;89.90;12;Polo;M",
            "C1;Polo;Lacoste;White;Men;Cotton;cheap;12;Polo;M",
            "C1;Polo;Lacoste;White;Men;Cotton;89,90;12;Polo;M",
            "C1;Polo;Lacoste;White;Men;Cotton;0;12;Polo;M",
            "C1;Polo;Lacoste;White;Men;Cotton;89.90;many;Polo;M",
            "C1;Polo;Lacoste;White;Men;Cotton;89.90;-1;Polo;M",
            "C1;Polo;Lacoste;White;Men;Cotton;89.90;12;Polo;HUGE",
            "C1;Polo;Lacoste;White;Men;Cotton;89.90;12;;M",
            ";Polo;Lacoste;White;Men;Cotton;89.90;12;Polo;M"
    })
    void damagedClothingLineIsRejected(String line) {
        assertThrows(IllegalArgumentException.class, () -> clothing.parse(line));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "F1;Air Max;Nike;White;Men;Leather;129.99;8;Sneakers;big",
            "F1;Air Max;Nike;White;Men;Leather;129.99;8;Sneakers;42.5",
            "F1;Air Max;Nike;White;Men;Leather;129.99;8;Sneakers;5",
            "F1;Air Max;Nike;White;Men;Leather;129.99;8;Sneakers"
    })
    void damagedFootwearLineIsRejected(String line) {
        assertThrows(IllegalArgumentException.class, () -> footwear.parse(line));
    }

    @Test
    void blankFileNameIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new ClothingCsvSource(" "));
        assertThrows(IllegalArgumentException.class, () -> new FootwearCsvSource(null));
    }
}
