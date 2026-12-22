package com.warehouse.dao;

import com.warehouse.util.Holder;

/**
 * Gives the upper layers the one shared {@link ProductDao}. The startup layer sets it up once.
 */
public final class DaoFactory {

    private static final Holder<ProductDao> HOLDER = new Holder<>("ProductDao");

    private DaoFactory() {
    }

    /**
     * @param dao the implementation to share; can be set only once
     */
    public static void init(ProductDao dao) {
        HOLDER.init(dao);
    }

    /**
     * @return the shared DAO
     * @throws IllegalStateException if {@link #init(ProductDao)} was not called
     */
    public static ProductDao getInstance() {
        return HOLDER.get();
    }

    /**
     * Removes the shared DAO. Meant for tests.
     */
    public static void reset() {
        HOLDER.reset();
    }
}
