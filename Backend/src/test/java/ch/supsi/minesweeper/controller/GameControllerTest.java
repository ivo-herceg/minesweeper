package ch.supsi.minesweeper.controller;

import ch.supsi.minesweeper.model.Difficulty;
import ch.supsi.minesweeper.model.Game;
import ch.supsi.minesweeper.model.GameState;
import ch.supsi.minesweeper.storage.Language;
import ch.supsi.minesweeper.storage.Settings;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

class GameControllerTest {

    private static class FakeView implements GameView {
        Game game;
        Settings settings;
        Path saved;
        GameError error;

        @Override
        public void showGame(Game game) {
            this.game = game;
        }

        @Override
        public void refresh(Game game) {
            assertSame(this.game, game);
        }

        @Override
        public void applySettings(Settings settings) {
            this.settings = settings;
        }

        @Override
        public void showSaved(Path file) {
            saved = file;
        }

        @Override
        public void showError(GameError error, Path file) {
            this.error = error;
        }
    }

    @TempDir
    Path folder;

    private final FakeView view = new FakeView();
    private GameController controller;

    @BeforeEach
    void start() {
        controller = new GameController(folder);
        controller.start(view);
    }

    @Test
    void savesAndResumesAGame() {
        controller.open(4, 4);
        List<String> board = view.game.toRows();
        controller.save();
        assertEquals(folder.resolve("saveData.json"), view.saved);

        controller.newGame();
        assertEquals(GameState.READY, view.game.state());
        controller.load(view.saved);
        assertEquals(board, view.game.toRows());
        assertNull(view.error);
    }

    @Test
    void savesAgainToTheFileChosenByTheUser() {
        controller.open(4, 4);
        Path chosen = folder.resolve("mine.json");
        controller.saveAs(chosen);
        view.saved = null;
        controller.save();
        assertEquals(chosen, view.saved);
    }

    @Test
    void aGameNotStartedIsNotSaved() {
        controller.save();
        assertNull(view.saved);
    }

    @Test
    void anInvalidFileLeavesTheCurrentGameUntouched() throws IOException {
        Game current = view.game;
        controller.load(Files.writeString(folder.resolve("bad.json"), "{oops"));
        assertEquals(GameError.INVALID_SAVE, view.error);
        assertSame(current, view.game);
        controller.load(folder.resolve("missing.json"));
        assertEquals(GameError.LOAD_FAILED, view.error);
    }

    @Test
    void changingTheLanguageKeepsTheGame() {
        Game current = view.game;
        Settings settings = new Settings(controller.settings().config(), Language.ENGLISH);
        controller.changeSettings(settings);
        assertSame(current, view.game);
        assertEquals(settings, view.settings);
        assertEquals(settings, new GameController(folder).settings());
    }

    @Test
    void changingTheBoardStartsANewGame() {
        Game current = view.game;
        controller.changeSettings(new Settings(Difficulty.EXPERT.config(), Language.ITALIAN));
        assertNotSame(current, view.game);
        assertEquals(Difficulty.EXPERT.config(), view.game.config());
    }
}
