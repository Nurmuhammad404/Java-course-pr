package com.warehouse.dao;

import com.warehouse.criteria.Range;
import com.warehouse.criteria.SearchCriteria;
import com.warehouse.entity.Category;
import com.warehouse.entity.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The tests write their own small data files into a temporary folder,
 * so they never touch the real inventory in the data folder.
 */
class CsvProductDaoTest {

    private static final String HEADER = "id;name;brand;color;gender;material;price;quantity;type;size\n";

    @TempDir
    Path dir;

    private CsvProductDao dao;

    @BeforeEach
    void setUp() throws IOException {
        Files.writeString(dir.resolve("clothing.csv"), HEADER
                + "C1;Polo;Lacoste;White;Men;Cotton;89.90;12;Polo;M\n"
                + "C2;Jeans;Levis;Blue;Women;Denim;59.00;3;Jeans;S\n"
                + "C3;Hoodie;Nike;Black;Unisex;Cotton;64.50;0;Hoodie;L\n");
        Files.writeString(dir.resolve("footwear.csv"), HEADER
                + "F1;Air Max;Nike;White;Men;Leather;129.99;8;Sneakers;42\n"
                + "F2;Boots;Timberland;Brown;Women;Leather;159.00;5;Boots;38\n");
        dao = new CsvProductDao(dir, List.of(new ClothingCsvSource("clothing.csv"),
                new FootwearCsvSource("footwear.csv")));
    }

    private static List<String> ids(List<Product> products) {
        return products.stream().map(Product::getId).collect(Collectors.toList());
    }

    @Test
    void emptyCriteriaFindsEverythingFromAllFiles() throws DaoException {
        assertEquals(List.of("C1", "C2", "C3", "F1", "F2"), ids(dao.find(new SearchCriteria())));
    }

    @Test
    void findsByBrandAcrossFiles() throws DaoException {
        assertEquals(List.of("C3", "F1"), ids(dao.find(new SearchCriteria().brand("Nike"))));
    }

    @Test
    void findsByCategory() throws DaoException {
        assertEquals(List.of("F1", "F2"), ids(dao.find(new SearchCriteria().category(Category.FOOTWEAR))));
    }

    @Test
    void findsByPriceRange() throws DaoException {
        assertEquals(List.of("C1", "F1"), ids(dao.find(new SearchCriteria().priceIn(Range.parse("80-130")))));
    }

    @Test
    void returnsEmptyListWhenNothingMatches() throws DaoException {
        assertTrue(dao.find(new SearchCriteria().brand("Unknown")).isEmpty());
    }

    @Test
    void damagedLinesCommentsAndBlankLinesAreSkipped() throws IOException, DaoException {
        Files.writeString(dir.resolve("clothing.csv"), HEADER
                + "C1;Polo;Lacoste;White;Men;Cotton;89.90;12;Polo;M\n"
                + "\n"
                + "# a comment\n"
                + "this line is damaged\n"
                + "C9;Shirt;Zara;Red;Men;Cotton;cheap;1;Shirt;M\n"
                + "C2;Jeans;Levis;Blue;Women;Denim;59.00;3;Jeans;S\n");
        assertEquals(List.of("C1", "C2", "F1", "F2"), ids(dao.find(new SearchCriteria())));
    }

    @Test
    void fileWithHeaderOnlyGivesNoProducts() throws IOException, DaoException {
        Files.writeString(dir.resolve("clothing.csv"), HEADER);
        assertEquals(List.of("F1", "F2"), ids(dao.find(new SearchCriteria())));
    }

    @Test
    void missingFileThrowsDaoException() throws IOException {
        Files.delete(dir.resolve("footwear.csv"));
        DaoException e = assertThrows(DaoException.class, () -> dao.find(new SearchCriteria()));
        assertTrue(e.getMessage().contains("footwear.csv"));
    }

    @Test
    void unreadableEncodingThrowsDaoException() throws IOException {
        Files.write(dir.resolve("clothing.csv"), new byte[]{(byte) 0xC3, (byte) 0x28, '\n'});
        assertThrows(DaoException.class, () -> dao.find(new SearchCriteria()));
    }

    @Test
    void nullCriteriaIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> dao.find(null));
    }

    @Test
    void invalidConstructorArgumentsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> new CsvProductDao(null, List.of(new ClothingCsvSource("a.csv"))));
        assertThrows(IllegalArgumentException.class, () -> new CsvProductDao(dir, List.of()));
    }
}
