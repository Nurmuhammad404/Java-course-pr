package com.warehouse.service;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ServiceFactoryTest {

    private final ProductService service = new ProductServiceImpl(criteria -> java.util.List.of());

    @AfterEach
    void tearDown() {
        ServiceFactory.reset();
    }

    @Test
    void returnsTheInitializedService() {
        ServiceFactory.init(service);
        assertSame(service, ServiceFactory.getInstance());
    }

    @Test
    void getInstanceBeforeInitFails() {
        assertThrows(IllegalStateException.class, ServiceFactory::getInstance);
    }

    @Test
    void secondInitFails() {
        ServiceFactory.init(service);
        assertThrows(IllegalStateException.class, () -> ServiceFactory.init(service));
    }
}
