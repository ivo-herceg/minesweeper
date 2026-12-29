package ch.supsi.minesweeper.storage;

import ch.supsi.minesweeper.model.Difficulty;
import ch.supsi.minesweeper.model.GameConfig;

import java.util.Locale;

/** User preferences. */
public record Settings(GameConfig config, Language language) {

    /** Beginner board, in the language of the system when it is available. */
    public static Settings defaults() {
        Language language = Language.fromCode(Locale.getDefault().getLanguage()).orElse(Language.ENGLISH);
        return new Settings(Difficulty.BEGINNER.config(), language);
    }
}
