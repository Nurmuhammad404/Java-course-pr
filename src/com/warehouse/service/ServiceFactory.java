package com.warehouse.service;

import com.warehouse.util.Holder;

/**
 * Gives the upper layers the shared {@link ProductService} and {@link UserService}. The startup layer sets them up once.
 */
public final class ServiceFactory {

    private static final Holder<ProductService> HOLDER = new Holder<>("ProductService");
    private static final Holder<UserService> USER_HOLDER = new Holder<>("UserService");

    private ServiceFactory() {
    }

    /**
     * @param service the implementation to share; can be set only once
     */
    public static void init(ProductService service) {
        HOLDER.init(service);
    }

    /**
     * @return the shared service
     * @throws IllegalStateException if {@link #init(ProductService)} was not called
     */
    public static ProductService getInstance() {
        return HOLDER.get();
    }

    /**
     * @param service the implementation to share; can be set only once
     */
    public static void initUserService(UserService service) {
        USER_HOLDER.init(service);
    }

    /**
     * @return the shared UserService
     * @throws IllegalStateException if it was not set up
     */
    public static UserService getUserService() {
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
