package com.warehouse.util;

import java.util.Objects;

/**
 * Holds one shared instance of a component (DAO, service, controller, view).
 * <p>
 * All the factories of the application use this class, so the "create once, get everywhere"
 * logic is written in one place only.
 *
 * @param <T> the type of the held component
 */
public final class Holder<T> {

    private final String name;
    private T value;

    /**
     * @param name name of the component, used in error messages
     */
    public Holder(String name) {
        this.name = name;
    }

    /**
     * Stores the instance. It can be done only once.
     *
     * @param newValue the instance to share, not null
     * @throws IllegalStateException if an instance is already stored
     */
    public synchronized void init(T newValue) {
        Objects.requireNonNull(newValue, name + " must not be null");
        if (value != null) {
            throw new IllegalStateException(name + " is already initialized");
        }
        value = newValue;
    }

    /**
     * @return the stored instance
     * @throws IllegalStateException if {@link #init(Object)} was not called yet
     */
    public synchronized T get() {
        if (value == null) {
            throw new IllegalStateException(name + " is not initialized");
        }
        return value;
    }

    /**
     * Forgets the stored instance. Used by the tests to start every test from a clean state.
     */
    public synchronized void reset() {
        value = null;
    }
}
