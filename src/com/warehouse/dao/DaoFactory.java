package com.warehouse.dao;

import com.warehouse.util.Holder;

/**
 * Gives the upper layers the shared {@link ProductDao} and {@link UserDao}. The startup layer sets them up once.
 */
public final class DaoFactory {

    private static final Holder<ProductDao> HOLDER = new Holder<>("ProductDao");
    private static final Holder<UserDao> USER_HOLDER = new Holder<>("UserDao");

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
     * @param dao the implementation to share; can be set only once
     */
    public static void initUserDao(UserDao dao) {
        USER_HOLDER.init(dao);
    }

    /**
     * @return the shared UserDao
     * @throws IllegalStateException if it was not set up
     */
    public static UserDao getUserDao() {
        return USER_HOLDER.get();
    }

    /**
     * Removes the shared objects. Meant for tests.
     */
    public static void reset() {
        HOLDER.reset();
        USER_HOLDER.reset();
    }
}
