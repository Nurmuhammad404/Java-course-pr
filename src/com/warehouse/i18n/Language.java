package com.warehouse.i18n;

/**
 * Languages of the user interface. The application uses one language at a time.
 */
public enum Language {
    ENGLISH("English"),
    UZBEK("O'zbekcha");

    private static Language current = ENGLISH;

    private final String label;

    Language(String label) {
        this.label = label;
    }

    /**
     * @return the name of the language, written in that language
     */
    public String getLabel() {
        return label;
    }

    /**
     * @return the language used now
     */
    public static Language getCurrent() {
        return current;
    }

    /**
     * @param language the language to use from now on, not null
     */
    public static void setCurrent(Language language) {
        if (language == null) {
            throw new IllegalArgumentException("Language must not be null");
        }
        current = language;
    }
}
