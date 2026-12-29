package ch.supsi.minesweeper.storage;

import ch.supsi.minesweeper.model.Difficulty;
import ch.supsi.minesweeper.model.Game;
import ch.supsi.minesweeper.model.GameConfig;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class StorageTest {

    @TempDir
    Path folder;

    @Test
    void aSavedGameIsRestoredAsItWas() throws IOException {
        Game game = new Game(Difficulty.INTERMEDIATE.config());
        game.open(0, 0);
        game.tick();
        for (int column = 0; column < 16; column++) {
            game.toggleFlag(15, column);
        }
        Path file = folder.resolve("new/folder/game.json");

        GameStorage storage = new GameStorage();
        storage.save(game, file);
        Game loaded = storage.load(file);

        assertEquals(game.toRows(), loaded.toRows());
        assertEquals(game.config(), loaded.config());
        assertEquals(game.state(), loaded.state());
        assertEquals(game.remainingMines(), loaded.remainingMines());
        assertEquals(1, loaded.elapsedSeconds());
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "{oops", "[]", "{}", "{\"board\":[null]}", "{\"board\":[\"*.\"]}",
            "{\"nBombe\":10,\"celleRimaste\":81}"})
    void invalidFilesAreReported(String content) throws IOException {
        Path file = Files.writeString(folder.resolve("game.json"), content);
        assertThrows(InvalidSaveException.class, () -> new GameStorage().load(file));
    }

    @Test
    void missingFilesAreNotReportedAsInvalid() {
        assertThrows(NoSuchFileException.class, () -> new GameStorage().load(folder.resolve("none.json")));
    }

    @Test
    void settingsAreRestored() throws IOException {
        SettingsStorage storage = new SettingsStorage(folder.resolve("new/app.properties"));
        assertEquals(Settings.defaults(), storage.load());
        Settings settings = new Settings(new GameConfig(12, 20, 33), Language.ENGLISH);
        storage.save(settings);
        assertEquals(settings, storage.load());
    }

    @Test
    void settingsOfThePreviousVersionStillWork() throws IOException {
        assertEquals(new Settings(new GameConfig(9, 9, 25), Language.ITALIAN),
                loadSettings("mineSweeper.bombs=25\nmineSweeper.language=it\n"));
    }

    @Test
    void invalidSettingsFallBackToTheDefaults() throws IOException {
        Settings defaults = Settings.defaults();
        assertEquals(defaults, loadSettings("mineSweeper.bombs=81\nmineSweeper.language=xx\n"));
        assertEquals(new Settings(defaults.config(), Language.ENGLISH),
                loadSettings("mineSweeper.bombs=many\nmineSweeper.language=en\n"));
    }

    private Settings loadSettings(String content) throws IOException {
        return new SettingsStorage(Files.writeString(folder.resolve("app.properties"), content)).load();
    }
}
