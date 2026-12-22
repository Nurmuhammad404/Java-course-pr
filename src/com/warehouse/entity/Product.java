package com.warehouse.entity;

import java.util.Objects;

/**
 * A product stored in the warehouse. Contains everything that clothes and footwear have in common;
 * {@link Clothing} and {@link Footwear} add their own properties.
 * <p>
 * Products are immutable: all values are checked once, in the constructor.
 */
public abstract class Product {

    private final String id;
    private final String name;
    private final String brand;
    private final String color;
    private final Gender gender;
    private final String material;
    private final double price;
    private final int quantity;

    /**
     * @param id       unique product code, not blank
     * @param name     product name, not blank
     * @param brand    brand name, not blank
     * @param color    main colour, not blank
     * @param gender   who the product is made for, not null
     * @param material main material, not blank
     * @param price    price of one item, greater than zero
     * @param quantity number of items in stock, zero or more
     * @throws IllegalArgumentException if any value is not valid
     */
    protected Product(String id, String name, String brand, String color, Gender gender,
                      String material, double price, int quantity) {
        this.id = requireText(id, "id");
        this.name = requireText(name, "name");
        this.brand = requireText(brand, "brand");
        this.color = requireText(color, "color");
        this.material = requireText(material, "material");
        if (gender == null) {
            throw new IllegalArgumentException("gender must not be empty");
        }
        this.gender = gender;
        if (!(price > 0) || Double.isInfinite(price)) {
            throw new IllegalArgumentException("price must be greater than 0, but was " + price);
        }
        this.price = price;
        if (quantity < 0) {
            throw new IllegalArgumentException("quantity must not be negative, but was " + quantity);
        }
        this.quantity = quantity;
    }

    /**
     * Checks that a text value is present and returns it without surrounding spaces.
     *
     * @param value     the value to check
     * @param fieldName name used in the error message
     * @return the trimmed value
     * @throws IllegalArgumentException if the value is null or blank
     */
    protected static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be empty");
        }
        return value.trim();
    }

    /**
     * @return the category of this product
     */
    public abstract Category getCategory();

    /**
     * @return the kind of product inside its category, e.g. {@code "Jeans"} or {@code "Sneakers"}
     */
    public abstract String getType();

    /**
     * @return the size as text: {@code "M"} for clothes, {@code "42"} for footwear
     */
    public abstract String getSizeLabel();

    /**
     * @return price of all items of this product together (price * quantity)
     */
    public double getTotalValue() {
        return price * quantity;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getBrand() {
        return brand;
    }

    public String getColor() {
        return color;
    }

    public Gender getGender() {
        return gender;
    }

    public String getMaterial() {
        return material;
    }

    public double getPrice() {
        return price;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Product other = (Product) o;
        return Double.compare(price, other.price) == 0
                && quantity == other.quantity
                && id.equals(other.id)
                && name.equals(other.name)
                && brand.equals(other.brand)
                && color.equals(other.color)
                && gender == other.gender
                && material.equals(other.material)
                && getType().equals(other.getType())
                && getSizeLabel().equals(other.getSizeLabel());
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, brand, color, gender, material, price, quantity,
                getType(), getSizeLabel());
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{id=" + id
                + ", name=" + name
                + ", brand=" + brand
                + ", type=" + getType()
                + ", size=" + getSizeLabel()
                + ", color=" + color
                + ", gender=" + gender
                + ", material=" + material
                + ", price=" + price
                + ", quantity=" + quantity
                + ", totalValue=" + getTotalValue() + "}";
    }
}
