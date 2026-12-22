package com.warehouse.view;

import com.warehouse.util.Holder;

/**
 * Gives the startup layer the one shared {@link View}. The startup layer sets it up once.
 */
public final class ViewFactory {

    private static final Holder<View> HOLDER = new Holder<>("View");

    private ViewFactory() {
    }

    /**
     * @param view the implementation to share; can be set only once
     */
    public static void init(View view) {
        HOLDER.init(view);
    }

    /**
     * @return the shared view
     * @throws IllegalStateException if {@link #init(View)} was not called
     */
    public static View getInstance() {
        return HOLDER.get();
    }

    /**
     * Removes the shared view. Meant for tests.
     */
    public static void reset() {
        HOLDER.reset();
    }
}
