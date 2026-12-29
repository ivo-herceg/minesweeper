package ch.supsi.minesweeper.controller;

import ch.supsi.minesweeper.model.Game;
import ch.supsi.minesweeper.storage.Settings;

import java.nio.file.Path;

/** What the {@link GameController} needs from the user interface. */
public interface GameView {

    /** Shows a different game, whose board may have another size. */
    void showGame(Game game);

    /** The game on screen has changed. */
    void refresh(Game game);

    /** The preferences have changed. */
    void applySettings(Settings settings);

    void showSaved(Path file);

    void showError(GameError error, Path file);
}
