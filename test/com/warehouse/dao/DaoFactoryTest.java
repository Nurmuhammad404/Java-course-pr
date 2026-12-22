package com.warehouse.dao;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DaoFactoryTest {

    private final ProductDao first = criteria -> List.of();
    private final ProductDao second = criteria -> List.of();

    @AfterEach
    void tearDown() {
        DaoFactory.reset();
    }

    @Test
    void returnsTheInitializedDao() {
        DaoFactory.init(first);
        assertSame(first, DaoFactory.getInstance());
    }

    @Test
    void getInstanceBeforeInitFails() {
        assertThrows(IllegalStateException.class, DaoFactory::getInstance);
    }

    @Test
    void secondInitDoesNotReplaceTheDao() {
        DaoFactory.init(first);
        assertThrows(IllegalStateException.class, () -> DaoFactory.init(second));
        assertSame(first, DaoFactory.getInstance());
    }
}
