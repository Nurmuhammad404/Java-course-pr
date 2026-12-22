package com.warehouse;

import com.warehouse.entity.Clothing;
import com.warehouse.entity.ClothingSize;
import com.warehouse.entity.Footwear;
import com.warehouse.entity.Gender;
import com.warehouse.entity.Product;

import java.util.List;

/**
 * Small sample inventory shared by the tests. It lives in the test folder only.
 */
public final class TestData {

    public static final Product POLO = new Clothing("C001", "Classic Polo", "Lacoste", "White",
            Gender.MEN, "Cotton", 89.90, 12, "Polo", ClothingSize.M);
    public static final Product JEANS = new Clothing("C002", "Slim Fit Jeans", "Levis", "Blue",
            Gender.WOMEN, "Denim", 59.00, 3, "Jeans", ClothingSize.S);
    public static final Product HOODIE = new Clothing("C003", "Logo Hoodie", "Nike", "Black",
            Gender.UNISEX, "Cotton", 64.50, 0, "Hoodie", ClothingSize.L);
    public static final Product SNEAKERS = new Footwear("F001", "Air Max 90", "Nike", "White",
            Gender.MEN, "Leather", 129.99, 8, "Sneakers", 42);
    public static final Product BOOTS = new Footwear("F002", "Winter Boots", "Timberland", "Brown",
            Gender.WOMEN, "Leather", 159.00, 5, "Boots", 38);

    private TestData() {
    }

    /**
     * @return a fresh list with all sample products, in id order
     */
    public static List<Product> all() {
        return List.of(POLO, JEANS, HOODIE, SNEAKERS, BOOTS);
    }
}
