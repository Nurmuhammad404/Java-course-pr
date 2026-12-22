package com.warehouse.criteria;

import com.warehouse.entity.Category;
import com.warehouse.entity.Gender;
import com.warehouse.entity.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * A set of conditions a product must meet to be found. A product matches when it meets
 * <b>all</b> conditions. A criteria object without conditions matches every product.
 * <p>
 * Every condition is a small lambda, so a new kind of condition needs only a new method here.
 * <pre>
 * SearchCriteria criteria = new SearchCriteria().brand("Nike").priceIn(Range.parse("50-100"));
 * </pre>
 */
public class SearchCriteria {

    private final List<Predicate<Product>> conditions = new ArrayList<>();

    /** Product has exactly this id (case is ignored). */
    public SearchCriteria id(String id) {
        String wanted = requireText(id, "id");
        return add(p -> p.getId().equalsIgnoreCase(wanted));
    }

    /** Product name contains this text (case is ignored). */
    public SearchCriteria nameContains(String text) {
        return add(contains(Product::getName, requireText(text, "name")));
    }

    /** Product is made by this brand (case is ignored). */
    public SearchCriteria brand(String brand) {
        String wanted = requireText(brand, "brand");
        return add(p -> p.getBrand().equalsIgnoreCase(wanted));
    }

    /** Product has this colour (case is ignored). */
    public SearchCriteria color(String color) {
        String wanted = requireText(color, "color");
        return add(p -> p.getColor().equalsIgnoreCase(wanted));
    }

    /** Product material contains this text (case is ignored). */
    public SearchCriteria materialContains(String text) {
        return add(contains(Product::getMaterial, requireText(text, "material")));
    }

    /** Product type (Jeans, Boots, ...) contains this text (case is ignored). */
    public SearchCriteria typeContains(String text) {
        return add(contains(Product::getType, requireText(text, "type")));
    }

    /** Product size label equals this text, e.g. {@code M} or {@code 42} (case is ignored). */
    public SearchCriteria size(String size) {
        String wanted = requireText(size, "size");
        return add(p -> p.getSizeLabel().equalsIgnoreCase(wanted));
    }

    /** Product belongs to this category. */
    public SearchCriteria category(Category category) {
        requireNotNull(category, "category");
        return add(p -> p.getCategory() == category);
    }

    /** Product is made for this gender group. */
    public SearchCriteria gender(Gender gender) {
        requireNotNull(gender, "gender");
        return add(p -> p.getGender() == gender);
    }

    /** Price of one item is inside the range. */
    public SearchCriteria priceIn(Range range) {
        requireNotNull(range, "price range");
        return add(p -> range.contains(p.getPrice()));
    }

    /** Number of items in stock is inside the range. */
    public SearchCriteria quantityIn(Range range) {
        requireNotNull(range, "quantity range");
        return add(p -> range.contains(p.getQuantity()));
    }

    /**
     * Adds any custom condition.
     *
     * @param condition the condition, not null
     * @return this object, to chain calls
     */
    public SearchCriteria add(Predicate<Product> condition) {
        requireNotNull(condition, "condition");
        conditions.add(condition);
        return this;
    }

    /**
     * @param product the product to check, not null
     * @return {@code true} if the product meets all conditions
     */
    public boolean matches(Product product) {
        return conditions.stream().allMatch(condition -> condition.test(product));
    }

    /**
     * @return {@code true} if no condition was added, so every product matches
     */
    public boolean isEmpty() {
        return conditions.isEmpty();
    }

    private static Predicate<Product> contains(Function<Product, String> getter, String text) {
        String wanted = text.toLowerCase(Locale.ROOT);
        return p -> getter.apply(p).toLowerCase(Locale.ROOT).contains(wanted);
    }

    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Search value for " + fieldName + " must not be empty");
        }
        return value.trim();
    }

    private static void requireNotNull(Object value, String fieldName) {
        if (value == null) {
            throw new IllegalArgumentException("Search value for " + fieldName + " must not be empty");
        }
    }
}
