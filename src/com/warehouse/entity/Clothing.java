package com.warehouse.entity;

/**
 * A piece of clothing: a product with a type (T-Shirt, Jeans, ...) and a clothing size.
 */
public class Clothing extends Product {

    private final String type;
    private final ClothingSize size;

    /**
     * @param type kind of clothing, not blank
     * @param size clothing size, not null
     * @throws IllegalArgumentException if a value is not valid, see
     *                                  {@link Product#Product(String, String, String, String, Gender, String, double, int)}
     */
    public Clothing(String id, String name, String brand, String color, Gender gender,
                    String material, double price, int quantity, String type, ClothingSize size) {
        super(id, name, brand, color, gender, material, price, quantity);
        this.type = requireText(type, "type");
        if (size == null) {
            throw new IllegalArgumentException("size must not be empty");
        }
        this.size = size;
    }

    @Override
    public Category getCategory() {
        return Category.CLOTHING;
    }

    @Override
    public String getType() {
        return type;
    }

    @Override
    public String getSizeLabel() {
        return size.name();
    }

    public ClothingSize getSize() {
        return size;
    }
}
