package ch.supsi.minesweeper.controller;

import ch.supsi.minesweeper.model.Game;
import ch.supsi.minesweeper.model.GameState;
import ch.supsi.minesweeper.storage.GameStorage;
import ch.supsi.minesweeper.storage.InvalidSaveException;
import ch.supsi.minesweeper.storage.Settings;
import ch.supsi.minesweeper.storage.SettingsStorage;

import java.io.IOException;
import java.nio.file.Path;

/** Turns the user's actions into changes to the game, and keeps the view up to date. */
public final class GameController {

    private static final String SETTINGS_FILE = "app.properties";
    private static final String DEFAULT_SAVE_FILE = "saveData.json";

    private final Path dataFolder;
    private final SettingsStorage settingsStorage;
    private final GameStorage gameStorage = new GameStorage();

    private GameView view;
    private Settings settings;
    private Game game;
    private Path saveFile;

    /** @param dataFolder where the preferences and, by default, the saved games are kept */
    public GameController(Path dataFolder) {
        this.dataFolder = dataFolder;
        this.settingsStorage = new SettingsStorage(dataFolder.resolve(SETTINGS_FILE));
        this.settings = settingsStorage.load();
    }

    public void start(GameView view) {
        this.view = view;
        view.applySettings(settings);
        newGame();
    }

    public Path dataFolder() {
        return dataFolder;
    }

    public Settings settings() {
        return settings;
    }

    public boolean isPlaying() {
        return game.state() == GameState.PLAYING;
    }

    public void newGame() {
        show(new Game(settings.config()), dataFolder.resolve(DEFAULT_SAVE_FILE));
    }

    public void open(int row, int column) {
        game.open(row, column);
        view.refresh(game);
    }

    public void toggleFlag(int row, int column) {
        game.toggleFlag(row, column);
        view.refresh(game);
    }

    public void tick() {
        if (isPlaying()) {
            game.tick();
            view.refresh(game);
        }
    }

    /** Saves to the file the game was last saved to or loaded from. */
    public void save() {
        saveAs(saveFile);
    }

    public void saveAs(Path file) {
        if (!isPlaying()) {
            return;
        }
        try {
            gameStorage.save(game, file);
            saveFile = file;
            view.showSaved(file);
        } catch (IOException e) {
            view.showError(GameError.SAVE_FAILED, file);
        }
    }

    public void load(Path file) {
        try {
            show(gameStorage.load(file), file);
        } catch (InvalidSaveException e) {
            view.showError(GameError.INVALID_SAVE, file);
        } catch (IOException e) {
            view.showError(GameError.LOAD_FAILED, file);
        }
    }

    /** Applies the new preferences; a new game starts only if the board has changed. */
    public void changeSettings(Settings newSettings) {
        boolean boardChanged = !newSettings.config().equals(settings.config());
        settings = newSettings;
        view.applySettings(settings);
        if (boardChanged) {
            newGame();
        } else {
            view.refresh(game);
        }
        try {
            settingsStorage.save(settings);
        } catch (IOException e) {
            view.showError(GameError.SETTINGS_NOT_SAVED, dataFolder);
        }
    }

    private void show(Game newGame, Path newSaveFile) {
        game = newGame;
        saveFile = newSaveFile;
        view.showGame(game);
    }
}
