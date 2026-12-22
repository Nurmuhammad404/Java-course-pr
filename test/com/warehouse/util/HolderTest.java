package com.warehouse.util;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

class HolderTest {

    @Test
    void returnsTheStoredInstance() {
        Holder<String> holder = new Holder<>("Text");
        holder.init("hello");
        assertSame("hello", holder.get());
    }

    @Test
    void getBeforeInitFails() {
        Holder<String> holder = new Holder<>("Text");
        IllegalStateException e = assertThrows(IllegalStateException.class, holder::get);
        assertEquals("Text is not initialized", e.getMessage());
    }

    @Test
    void secondInitFailsAndKeepsFirstValue() {
        Holder<String> holder = new Holder<>("Text");
        holder.init("first");
        assertThrows(IllegalStateException.class, () -> holder.init("second"));
        assertEquals("first", holder.get());
    }

    @Test
    void nullIsRejected() {
        assertThrows(NullPointerException.class, () -> new Holder<String>("Text").init(null));
    }

    @Test
    void resetAllowsNewInit() {
        Holder<String> holder = new Holder<>("Text");
        holder.init("first");
        holder.reset();
        holder.init("second");
        assertEquals("second", holder.get());
    }
}
