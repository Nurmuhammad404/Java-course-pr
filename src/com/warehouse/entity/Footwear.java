package com.warehouse.entity;

/**
 * A pair of shoes: a product with a type (Sneakers, Boots, ...) and a European shoe size.
 */
public class Footwear extends Product {

    /** Smallest accepted EU shoe size (small children's shoes). */
    public static final int MIN_SHOE_SIZE = 16;
    /** Biggest accepted EU shoe size. */
    public static final int MAX_SHOE_SIZE = 52;

    private final String type;
    private final int shoeSize;

    /**
     * @param type     kind of footwear, not blank
     * @param shoeSize EU shoe size between {@link #MIN_SHOE_SIZE} and {@link #MAX_SHOE_SIZE}
     * @throws IllegalArgumentException if a value is not valid, see
     *                                  {@link Product#Product(String, String, String, String, Gender, String, double, int)}
     */
    public Footwear(String id, String name, String brand, String color, Gender gender,
                    String material, double price, int quantity, String type, int shoeSize) {
        super(id, name, brand, color, gender, material, price, quantity);
        this.type = requireText(type, "type");
        if (shoeSize < MIN_SHOE_SIZE || shoeSize > MAX_SHOE_SIZE) {
            throw new IllegalArgumentException("shoe size must be between " + MIN_SHOE_SIZE
                    + " and " + MAX_SHOE_SIZE + ", but was " + shoeSize);
        }
        this.shoeSize = shoeSize;
    }

    @Override
    public Category getCategory() {
        return Category.FOOTWEAR;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public String getSizeLabel() {
        return String.valueOf(shoeSize);
    }

    public int getShoeSize() {
        return shoeSize;
    }
}
