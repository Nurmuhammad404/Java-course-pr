package com.warehouse.controller;

import com.warehouse.util.Holder;

/**
 * Gives the view layer the one shared {@link Controller}. The startup layer sets it up once.
 */
public final class ControllerFactory {

    private static final Holder<Controller> HOLDER = new Holder<>("Controller");

    private ControllerFactory() {
    }

    /**
     * @param controller the implementation to share; can be set only once
     */
    public static void init(Controller controller) {
        HOLDER.init(controller);
    }

    /**
     * @return the shared controller
     * @throws IllegalStateException if {@link #init(Controller)} was not called
     */
    public static Controller getInstance() {
        return HOLDER.get();
    }

    /**
     * Removes the shared controller. Meant for tests.
     */
    public static void reset() {
        HOLDER.reset();
    }
}
