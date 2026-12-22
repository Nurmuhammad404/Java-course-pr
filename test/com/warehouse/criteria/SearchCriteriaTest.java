package com.warehouse.criteria;

import com.warehouse.TestData;
import com.warehouse.entity.Category;
import com.warehouse.entity.Gender;
import com.warehouse.entity.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SearchCriteriaTest {

    private static List<String> idsOf(SearchCriteria criteria) {
        return TestData.all().stream()
                .filter(criteria::matches)
                .map(Product::getId)
                .collect(Collectors.toList());
    }

    @Test
    void emptyCriteriaMatchesEverything() {
        SearchCriteria criteria = new SearchCriteria();
        assertTrue(criteria.isEmpty());
        assertEquals(5, idsOf(criteria).size());
    }

    @Test
    void idIgnoresCase() {
        assertEquals(List.of("C002"), idsOf(new SearchCriteria().id("c002")));
    }

    @Test
    void nameContainsIgnoresCase() {
        assertEquals(List.of("C001"), idsOf(new SearchCriteria().nameContains("POLO")));
    }

    @Test
    void brandMustBeEqual() {
        assertEquals(List.of("C003", "F001"), idsOf(new SearchCriteria().brand("nike")));
        assertEquals(List.of(), idsOf(new SearchCriteria().brand("Nik")));
    }

    @Test
    void categoryFiltersByKind() {
        assertEquals(List.of("F001", "F002"), idsOf(new SearchCriteria().category(Category.FOOTWEAR)));
    }

    @Test
    void genderFilters() {
        assertEquals(List.of("C002", "F002"), idsOf(new SearchCriteria().gender(Gender.WOMEN)));
    }

    @Test
    void sizeWorksForClothesAndShoes() {
        assertEquals(List.of("C001"), idsOf(new SearchCriteria().size("m")));
        assertEquals(List.of("F001"), idsOf(new SearchCriteria().size("42")));
    }

    @Test
    void colorMaterialAndTypeFilters() {
        assertEquals(List.of("C001", "F001"), idsOf(new SearchCriteria().color("white")));
        assertEquals(List.of("C002"), idsOf(new SearchCriteria().materialContains("den")));
        assertEquals(List.of("F002"), idsOf(new SearchCriteria().typeContains("boot")));
    }

    @Test
    void priceRangeIncludesBorders() {
        assertEquals(List.of("C002", "C003"), idsOf(new SearchCriteria().priceIn(new Range(59.00, 64.50))));
    }

    @Test
    void quantityRangeFindsLowStock() {
        assertEquals(List.of("C002", "C003"), idsOf(new SearchCriteria().quantityIn(Range.parse("-3"))));
    }

    @Test
    void allConditionsMustBeMet() {
        SearchCriteria criteria = new SearchCriteria()
                .brand("Nike")
                .category(Category.FOOTWEAR)
                .priceIn(Range.parse("100-"));
        assertEquals(List.of("F001"), idsOf(criteria));
    }

    @Test
    void customConditionCanBeAdded() {
        assertEquals(List.of("C003"), idsOf(new SearchCriteria().add(p -> p.getQuantity() == 0)));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void blankTextIsRejected(String text) {
        assertThrows(IllegalArgumentException.class, () -> new SearchCriteria().brand(text));
        assertThrows(IllegalArgumentException.class, () -> new SearchCriteria().nameContains(text));
    }

    @Test
    void nullObjectsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new SearchCriteria().category(null));
        assertThrows(IllegalArgumentException.class, () -> new SearchCriteria().priceIn(null));
        assertThrows(IllegalArgumentException.class, () -> new SearchCriteria().add(null));
    }
}
