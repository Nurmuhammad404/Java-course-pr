package com.warehouse.dao;

import com.warehouse.entity.Clothing;
import com.warehouse.entity.ClothingSize;
import com.warehouse.entity.Product;

/**
 * CSV file with clothes. Extra fields: {@code type;size}, e.g. {@code Jeans;M}.
 */
public class ClothingCsvSource extends AbstractCsvSource {

    private static final int TYPE = 0;
    private static final int SIZE = 1;

    /**
     * @param fileName name of the CSV file, e.g. {@code clothing.csv}
     */
    public ClothingCsvSource(String fileName) {
        super(fileName);
    }

    @Override
    protected int extraFieldCount() {
        return 2;
    }

    @Override
    protected Product create(BaseData base, String[] extra) {
        return new Clothing(base.id(), base.name(), base.brand(), base.color(), base.gender(),
                base.material(), base.price(), base.quantity(),
                extra[TYPE], ClothingSize.parse(extra[SIZE]));
    }
}
