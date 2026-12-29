package ch.supsi.minesweeper.storage;

import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/** Languages the game is translated into. */
public enum Language {
    ITALIAN("it", "Italiano"),
    ENGLISH("en", "English");

    private final String code;
    private final String displayName;

    Language(String code, String displayName) {
        this.code = code;
        this.displayName = displayName;
    }

    public String code() {
        return code;
    }

    public Locale locale() {
        return Locale.forLanguageTag(code);
    }

    public static Optional<Language> fromCode(String code) {
        return Arrays.stream(values()).filter(language -> language.code.equalsIgnoreCase(code)).findFirst();
    }

    /** Name of the language in the language itself. */
    @Override
    public String toString() {
        return displayName;
    }
}
