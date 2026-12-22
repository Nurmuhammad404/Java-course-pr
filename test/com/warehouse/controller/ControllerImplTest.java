package com.warehouse.controller;

import com.warehouse.TestData;
import com.warehouse.dao.DaoException;
import com.warehouse.dao.ProductDao;
import com.warehouse.service.ProductServiceImpl;
import com.warehouse.service.ServiceFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests the controller together with the real service, on top of a fake DAO.
 */
class ControllerImplTest {

    private final Controller controller = new ControllerImpl();

    @BeforeEach
    void setUp() {
        useDao(criteria -> TestData.all().stream().filter(criteria::matches).collect(Collectors.toList()));
    }

    @AfterEach
    void tearDown() {
        ServiceFactory.reset();
    }

    private static void useDao(ProductDao dao) {
        ServiceFactory.reset();
        ServiceFactory.init(new ProductServiceImpl(dao));
    }

    private Response run(String text) {
        return controller.execute(new Request(text));
    }

    /** Position of an id in the response text; used to check the order of rows. */
    private static int position(Response response, String id) {
        int index = response.text().indexOf(id);
        assertTrue(index >= 0, id + " is missing in:\n" + response.text());
        return index;
    }

    // --- find ---

    @Test
    void findShowsMatchingProductsWithDetails() {
        Response response = run("find brand=nike");
        assertTrue(response.ok());
        assertFalse(response.exit());
        String text = response.text();
        assertTrue(text.contains("C003"));
        assertTrue(text.contains("F001"));
        assertFalse(text.contains("C001"));
        assertTrue(text.contains("129.99"), "price is shown");
        assertTrue(text.contains("Found 2 product(s)"));
    }

    @Test
    void findCombinesParameters() {
        Response response = run("find category=footwear gender=men size=42");
        assertTrue(response.ok());
        assertTrue(response.text().contains("F001"));
        assertTrue(response.text().contains("Found 1 product(s)"));
    }

    @Test
    void findWithQuotedValue() {
        Response response = run("find name=\"slim fit\"");
        assertTrue(response.ok());
        assertTrue(response.text().contains("C002"));
    }

    @Test
    void findByPriceRangeAndQuantity() {
        assertTrue(run("find price=-60").text().contains("C002"));
        assertTrue(run("find quantity=0").text().contains("C003"));
    }

    @Test
    void findWithoutMatchesSaysNothingWasFound() {
        Response response = run("find brand=Unknown");
        assertTrue(response.ok());
        assertEquals("No products found.", response.text());
    }

    @Test
    void findCanBeSorted() {
        Response response = run("find category=footwear sort=price order=desc");
        assertTrue(position(response, "F002") < position(response, "F001"));
    }

    // --- list ---

    @Test
    void listShowsEverythingSortedById() {
        Response response = run("list");
        assertTrue(response.ok());
        assertTrue(response.text().contains("Found 5 product(s)"));
        assertTrue(position(response, "C001") < position(response, "C002"));
        assertTrue(position(response, "C003") < position(response, "F001"));
    }

    @Test
    void listSortedByPriceDescending() {
        Response response = run("list sort=price order=desc");
        assertTrue(position(response, "F002") < position(response, "F001"));
        assertTrue(position(response, "F001") < position(response, "C001"));
        assertTrue(position(response, "C001") < position(response, "C003"));
        assertTrue(position(response, "C003") < position(response, "C002"));
    }

    @Test
    void listCanBeNarrowedDown() {
        Response response = run("list category=clothing sort=quantity");
        assertTrue(response.text().contains("Found 3 product(s)"));
        assertFalse(response.text().contains("F001"));
    }

    // --- stats, help, exit ---

    @Test
    void statsShowsTotals() {
        Response response = run("stats");
        assertTrue(response.ok());
        assertTrue(response.text().contains("Clothing"));
        assertTrue(response.text().contains("Footwear"));
        assertTrue(response.text().contains("Total"));
    }

    @Test
    void helpListsAllCommands() {
        Response response = run("help");
        assertTrue(response.ok());
        for (String command : new String[]{"find", "list", "stats", "help", "exit"}) {
            assertTrue(response.text().contains(command), command + " is missing in the help");
        }
        assertTrue(response.text().contains("price"));
    }

    @Test
    void exitAsksTheApplicationToStop() {
        Response response = run("exit");
        assertTrue(response.ok());
        assertTrue(response.exit());
    }

    @Test
    void commandNamesIgnoreCase() {
        assertTrue(run("LIST").ok());
        assertTrue(run("Exit").exit());
    }

    // --- wrong input ---

    @ParameterizedTest
    @ValueSource(strings = {
            "", "   ",
            "finde", "show all", "42",
            "find", "find sort=price", "find order=desc",
            "find brand", "find brand=", "find =Nike", "find brand=Nike brand=Adidas",
            "find colour=red",
            "find price=abc", "find price=80-20", "find price=-", "find price=1-2-3",
            "find quantity=many",
            "find category=hats", "find gender=robot",
            "find id=", "find name=\"unclosed",
            "list sort=weight", "list order=up", "list foo=bar",
            "stats now", "help me", "exit now"
    })
    void wrongRequestsGiveAnErrorAndDoNotStopTheApplication(String text) {
        Response response = run(text);
        assertFalse(response.ok(), "should fail: '" + text + "'");
        assertFalse(response.exit());
        assertFalse(response.text().isBlank());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "foo|Unknown command 'foo'",
            "find|at least one search parameter",
            "find colour=red|Unknown parameter 'colour'",
            "find price=abc|Invalid value for 'price'",
            "list sort=weight|Cannot sort by 'weight'"
    })
    void errorMessagesTellWhatIsWrong(String text, String expectedPart) {
        assertTrue(run(text).text().contains(expectedPart));
    }

    // --- failures of the lower layers ---

    @Test
    void unavailableDataIsReportedAndApplicationKeepsRunning() {
        useDao(criteria -> {
            throw new DaoException("Data file not found: data/clothing.csv");
        });
        Response response = run("find brand=Nike");
        assertFalse(response.ok());
        assertFalse(response.exit());
        assertTrue(response.text().contains("Data file not found"));
        assertFalse(run("stats").ok());
        assertTrue(run("help").ok(), "commands that need no data still work");
    }

    @Test
    void unexpectedErrorIsReportedWithoutDetails() {
        useDao(criteria -> {
            throw new IllegalStateException("bug in the data layer");
        });
        Response response = run("list");
        assertFalse(response.ok());
        assertFalse(response.exit());
        assertFalse(response.text().contains("bug in the data layer"));
    }
}
