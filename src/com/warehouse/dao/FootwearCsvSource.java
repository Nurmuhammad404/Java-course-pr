package com.warehouse.dao;

import com.warehouse.entity.Footwear;
import com.warehouse.entity.Product;

/**
 * CSV file with footwear. Extra fields: {@code type;shoeSize}, e.g. {@code Sneakers;42}.
 */
public class FootwearCsvSource extends AbstractCsvSource {

    private static final int TYPE = 0;
    private static final int SHOE_SIZE = 1;

    /**
     * @param fileName name of the CSV file, e.g. {@code footwear.csv}
     */
    public FootwearCsvSource(String fileName) {
        super(fileName);
    }

    @Override
    protected int extraFieldCount() {
        return 2;
    }

    @Override
    protected Product create(BaseData base, String[] extra) {
        return new Footwear(base.id(), base.name(), base.brand(), base.color(), base.gender(),
                base.material(), base.price(), base.quantity(),
                extra[TYPE], parseShoeSize(extra[SHOE_SIZE]));
    }

    private static int parseShoeSize(String text) {
        try {
            return Integer.parseInt(text.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid shoe size '" + text.trim() + "'");
        }
    }
}
