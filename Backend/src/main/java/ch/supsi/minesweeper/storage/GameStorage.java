package ch.supsi.minesweeper.storage;

import ch.supsi.minesweeper.model.Game;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/** Saves and loads games as JSON files. */
public final class GameStorage {

    private record SavedGame(int elapsedSeconds, List<String> board) {
    }

    private final Gson gson = new GsonBuilder().setPrettyPrinting().create();

    public void save(Game game, Path file) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Files.writeString(file, gson.toJson(new SavedGame(game.elapsedSeconds(), game.toRows())));
    }

    /**
     * @throws InvalidSaveException if the file can be read but does not contain a valid game
     * @throws IOException          if the file cannot be read
     */
    public Game load(Path file) throws IOException {
        try {
            SavedGame saved = gson.fromJson(Files.readString(file), SavedGame.class);
            if (saved == null) {
                throw new InvalidSaveException("Empty file: " + file, null);
            }
            return Game.fromRows(saved.board(), saved.elapsedSeconds());
        } catch (JsonParseException | IllegalArgumentException | CharacterCodingException e) {
            throw new InvalidSaveException("Not a valid saved game: " + file, e);
        }
    }
}
