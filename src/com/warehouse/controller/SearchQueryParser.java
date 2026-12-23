package com.warehouse.controller;

import com.warehouse.criteria.Range;
import com.warehouse.criteria.SearchCriteria;
import com.warehouse.criteria.SortField;
import com.warehouse.criteria.SortOrder;
import com.warehouse.entity.Category;
import com.warehouse.entity.Gender;
import com.warehouse.i18n.Text;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.stream.Collectors;

/**
 * Turns the options of a {@code find} or {@code list} command into a {@link SearchQuery} and checks them.
 * <p>
 * Every supported search parameter is registered once, with its description. To support a new
 * parameter, add one more {@code register(...)} line.
 */
final class SearchQueryParser {

    static final String SORT = "sort";
    static final String ORDER = "order";

    private static final Map<String, Parameter> PARAMETERS = new LinkedHashMap<>();

    static {
        register("id", "exact product id, e.g. id=C001", SearchCriteria::id);
        register("name", "part of the name, e.g. name=hoodie", SearchCriteria::nameContains);
        register("brand", "exact brand, e.g. brand=Nike", SearchCriteria::brand);
        register("category", "clothing (or clothes) / footwear (or shoes)",
                (criteria, value) -> criteria.category(Category.parse(value)));
        register("type", "part of the type, e.g. type=jeans", SearchCriteria::typeContains);
        register("color", "exact colour, e.g. color=black", SearchCriteria::color);
        register("material", "part of the material, e.g. material=leather", SearchCriteria::materialContains);
        register("gender", "men / women / kids / unisex",
                (criteria, value) -> criteria.gender(Gender.parse(value)));
        register("size", "clothing size (XS..XXL) or shoe size, e.g. size=M or size=42", SearchCriteria::size);
        register("price", "price range: 20-80, 20- (from 20), -80 (up to 80) or 50 (exactly)",
                (criteria, value) -> criteria.priceIn(Range.parse(value)));
        register("quantity", "items in stock, same forms as price, e.g. quantity=-5 for low stock",
                (criteria, value) -> criteria.quantityIn(Range.parse(value)));
    }

    private SearchQueryParser() {
    }

    private static void register(String key, String description, BiConsumer<SearchCriteria, String> action) {
        PARAMETERS.put(key, new Parameter(description, action));
    }

    /**
     * @param options the {@code key=value} options of the command
     * @return the search conditions and the sort settings
     * @throws CommandException if an option is unknown or has an invalid value
     */
    static SearchQuery parse(Map<String, String> options) throws CommandException {
        SearchCriteria criteria = new SearchCriteria();
        SortField field = SortField.ID;
        SortOrder order = SortOrder.ASC;

        for (Map.Entry<String, String> option : options.entrySet()) {
            String key = option.getKey();
            String value = option.getValue();
            try {
                if (SORT.equals(key)) {
                    field = SortField.parse(value);
                } else if (ORDER.equals(key)) {
                    order = SortOrder.parse(value);
                } else if (PARAMETERS.containsKey(key)) {
                    PARAMETERS.get(key).action().accept(criteria, value);
                } else {
                    throw new CommandException("Unknown parameter '" + key + "'. Allowed parameters: "
                            + allowedNames());
                }
            } catch (IllegalArgumentException e) {
                throw new CommandException(Text.INVALID_VALUE.get(key, value, e.getMessage()));
            }
        }
        return new SearchQuery(criteria, field, order);
    }

    /**
     * @return one line of help for every search parameter, in the order they are registered
     */
    static List<String> describeParameters() {
        return PARAMETERS.entrySet().stream()
                .map(entry -> entry.getKey() + " - " + entry.getValue().description())
                .collect(Collectors.toList());
    }

    private static String allowedNames() {
        return String.join(", ", PARAMETERS.keySet()) + ", " + SORT + ", " + ORDER;
    }

    private record Parameter(String description, BiConsumer<SearchCriteria, String> action) {
    }
}
