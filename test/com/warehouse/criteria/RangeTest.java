package com.warehouse.criteria;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RangeTest {

    @Test
    void containsIncludesBothEnds() {
        Range range = new Range(10, 20);
        assertTrue(range.contains(10));
        assertTrue(range.contains(15.5));
        assertTrue(range.contains(20));
        assertFalse(range.contains(9.99));
        assertFalse(range.contains(20.01));
    }

    @Test
    void startBiggerThanEndIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> new Range(5, 1));
    }

    @Test
    void parseClosedRange() {
        assertEquals(new Range(20, 80), Range.parse("20-80"));
        assertEquals(new Range(20.5, 80), Range.parse(" 20.5 - 80 "));
    }

    @Test
    void parseOpenRanges() {
        Range atLeast = Range.parse("20-");
        assertTrue(atLeast.contains(1_000_000));
        assertFalse(atLeast.contains(19));

        Range atMost = Range.parse("-5");
        assertTrue(atMost.contains(0));
        assertFalse(atMost.contains(6));
    }

    @Test
    void parseSingleNumberMeansExactValue() {
        Range exact = Range.parse("50");
        assertTrue(exact.contains(50));
        assertFalse(exact.contains(51));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"  ", "-", "abc", "10-abc", "abc-10", "80-20", "NaN", "Infinity", "1-2-3"})
    void parseInvalidTextFails(String text) {
        assertThrows(IllegalArgumentException.class, () -> Range.parse(text));
    }
}
