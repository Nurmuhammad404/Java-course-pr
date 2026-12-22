package com.warehouse.service;

import com.warehouse.util.Holder;

/**
 * Gives the upper layers the one shared {@link ProductService}. The startup layer sets it up once.
 */
public final class ServiceFactory {

    private static final Holder<ProductService> HOLDER = new Holder<>("ProductService");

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
     * Removes the shared service. Meant for tests.
     */
    public static void reset() {
        HOLDER.reset();
    }
}
