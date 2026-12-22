package com.warehouse.config;

/**
 * Prepares the application before it starts: creates the objects of all layers and registers
 * them in their factories.
 */
public interface Config {

    /**
     * Creates and registers the DAO, service, controller and view.
     *
     * @throws ConfigException if the settings are missing or not valid
     */
    void init();
}
