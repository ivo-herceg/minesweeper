package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.controller.GameError;
import ch.supsi.minesweeper.model.Difficulty;
import ch.supsi.minesweeper.storage.Language;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TranslationsTest {

    @Test
    void theLanguagesHaveTheSameTexts() {
        assertEquals(
                Translations.of(Language.ITALIAN).bundle().keySet(),
                Translations.of(Language.ENGLISH).bundle().keySet());
    }

    @ParameterizedTest
    @EnumSource(Language.class)
    void everyErrorAndDifficultyIsTranslated(Language language) {
        Translations texts = Translations.of(language);
        for (GameError error : GameError.values()) {
            assertTrue(texts.get("error." + error, "C:\\games").contains("C:\\games"));
        }
        for (Difficulty difficulty : Difficulty.values()) {
            assertTrue(texts.bundle().containsKey("difficulty." + difficulty));
        }
    }

    @Test
    void formatsTheTime() {
        assertEquals("0:05", MainWindow.formatTime(5));
        assertEquals("12:34", MainWindow.formatTime(754));
    }
}
