package com.warehouse.controller;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RequestParserTest {

    @Test
    void commandWithoutOptions() throws CommandException {
        CommandLine line = RequestParser.parse("exit");
        assertEquals("exit", line.name());
        assertTrue(line.options().isEmpty());
    }

    @Test
    void commandNameAndKeysAreLowerCased() throws CommandException {
        CommandLine line = RequestParser.parse("FIND Brand=Nike");
        assertEquals("find", line.name());
        assertEquals(Map.of("brand", "Nike"), line.options());
    }

    @Test
    void severalOptionsAndExtraSpaces() throws CommandException {
        CommandLine line = RequestParser.parse("   find   brand=Nike    price=50-100  ");
        assertEquals(Map.of("brand", "Nike", "price", "50-100"), line.options());
    }

    @Test
    void quotedValueKeepsSpaces() throws CommandException {
        CommandLine line = RequestParser.parse("find name=\"Slim Fit Jeans\" brand=Levis");
        assertEquals("Slim Fit Jeans", line.options().get("name"));
        assertEquals("Levis", line.options().get("brand"));
    }

    @Test
    void valueMayContainEqualsSign() throws CommandException {
        assertEquals("a=b", RequestParser.parse("find name=a=b").options().get("name"));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   ", "\t"})
    void emptyRequestIsRejected(String text) {
        String safeText = text == null ? "" : text;
        assertThrows(CommandException.class, () -> RequestParser.parse(safeText));
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "find brand",
            "find =Nike",
            "find brand=",
            "find brand=\"\"",
            "find brand=Nike brand=Adidas",
            "find name=\"Slim Fit",
            "find brand = Nike"
    })
    void wrongFormatIsRejected(String text) {
        assertThrows(CommandException.class, () -> RequestParser.parse(text));
    }
}
