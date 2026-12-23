package com.warehouse.i18n;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TextTest {

    @AfterEach
    void tearDown() {
        Language.setCurrent(Language.ENGLISH);
    }

    @Test
    void textFollowsTheCurrentLanguage() {
        assertEquals("Profile", Text.PROFILE.get());
        Language.setCurrent(Language.UZBEK);
        assertEquals("Profil", Text.PROFILE.get());
        assertEquals("Xush kelibsiz, Ali!", Text.WELCOME.get("Ali"));
    }

    @ParameterizedTest
    @EnumSource(Text.class)
    void everyTextExistsInEveryLanguage(Text text) {
        for (Language language : Language.values()) {
            assertFalse(text.in(language).isBlank());
        }
    }

    @Test
    void textsWithValuesWorkInEveryLanguage() {
        for (Language language : Language.values()) {
            Language.setCurrent(language);
            assertTrue(Text.FOUND.get(3, 15, "99.00").contains("99.00"));
            assertTrue(Text.INVALID_VALUE.get("price", "abc", "not a number").contains("price"));
            assertTrue(Text.WRONG_CHOICE.get(5).contains("5"));
            assertTrue(Text.TOO_LONG.get(500).contains("500"));
            assertTrue(Text.NO_DATA.get("x.csv").contains("x.csv"));
        }
    }

    @Test
    void nullLanguageIsRejected() {
        assertThrows(IllegalArgumentException.class, () -> Language.setCurrent(null));
    }
}
