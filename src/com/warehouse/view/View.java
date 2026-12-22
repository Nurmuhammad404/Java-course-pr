package com.warehouse.view;

/**
 * The user interface of the application.
 */
public interface View {

    /**
     * Shows the application info and the menu, then handles commands until the user exits.
     */
    void start();

    /**
     * Tells the user that something unexpected happened and the application cannot continue.
     */
    void crash();
}
