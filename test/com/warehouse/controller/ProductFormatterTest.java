package com.warehouse.controller;

import com.warehouse.TestData;
import com.warehouse.entity.Category;
import com.warehouse.service.InventorySummary;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ProductFormatterTest {

    @Test
    void moneyUsesTwoDecimalsAndDot() {
        assertEquals("89.90", ProductFormatter.money(89.9));
        assertEquals("0.00", ProductFormatter.money(0));
        assertEquals("1078.80", ProductFormatter.money(1078.8));
    }

    @Test
    void emptyListGivesNotFoundMessage() {
        assertEquals("No products found.", ProductFormatter.formatProducts(List.of()));
    }

    @Test
    void productTableHasHeaderRowsAndTotals() {
        String text = ProductFormatter.formatProducts(List.of(TestData.POLO, TestData.SNEAKERS));
        String[] lines = text.split(System.lineSeparator());

        assertTrue(lines[0].startsWith("ID"));
        assertTrue(lines[0].contains("Price") && lines[0].contains("Qty") && lines[0].contains("Total"));
        assertTrue(lines[1].startsWith("---"));
        assertTrue(lines[2].startsWith("C001"));
        assertTrue(lines[2].contains("Classic Polo"));
        assertTrue(lines[2].contains("89.90"));
        assertTrue(lines[3].startsWith("F001"));
        // 12 * 89.90 + 8 * 129.99 = 2118.72
        assertEquals("Found 2 product(s), 20 item(s) in stock, total value 2118.72", lines[4]);
    }

    @Test
    void columnsAreAligned() {
        String[] lines = ProductFormatter.formatProducts(List.of(TestData.POLO, TestData.SNEAKERS))
                .split(System.lineSeparator());
        // the "Name" column starts at the same place in the header and in every row
        int nameColumn = lines[0].indexOf("Name");
        assertEquals("Classic Polo", lines[2].substring(nameColumn, nameColumn + "Classic Polo".length()));
        assertEquals("Air Max 90", lines[3].substring(nameColumn, nameColumn + "Air Max 90".length()));
    }

    @Test
    void summaryTableHasRowPerCategoryAndTotal() {
        InventorySummary summary = new InventorySummary(Map.of(
                Category.CLOTHING, new InventorySummary.CategoryStats(2, 10, 100.0),
                Category.FOOTWEAR, new InventorySummary.CategoryStats(1, 5, 50.5)));
        String text = ProductFormatter.formatSummary(summary);

        assertTrue(text.indexOf("Clothing") < text.indexOf("Footwear"));
        assertTrue(text.indexOf("Footwear") < text.indexOf("Total"));
        assertTrue(text.contains("150.50"));
    }
}
