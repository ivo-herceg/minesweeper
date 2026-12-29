package ch.supsi.minesweeper.storage;

import ch.supsi.minesweeper.model.GameConfig;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/** Reads and writes the preferences in a {@code .properties} file. */
public final class SettingsStorage {

    private static final System.Logger LOGGER = System.getLogger(SettingsStorage.class.getName());

    private static final String ROWS = "mineSweeper.rows";
    private static final String COLUMNS = "mineSweeper.columns";
    private static final String MINES = "mineSweeper.bombs";
    private static final String LANGUAGE = "mineSweeper.language";

    private final Path file;

    public SettingsStorage(Path file) {
        this.file = file;
    }

    /** Never fails: whatever is missing or invalid is replaced by its default value. */
    public Settings load() {
        Settings defaults = Settings.defaults();
        if (Files.notExists(file)) {
            return defaults;
        }
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(file)) {
            properties.load(reader);
        } catch (IOException | IllegalArgumentException e) {
            LOGGER.log(System.Logger.Level.WARNING, "Cannot read " + file + ", using the default settings", e);
            return defaults;
        }
        return new Settings(
                readConfig(properties, defaults.config()),
                Language.fromCode(properties.getProperty(LANGUAGE, "").trim()).orElse(defaults.language()));
    }

    private GameConfig readConfig(Properties properties, GameConfig defaults) {
        try {
            return new GameConfig(
                    readInt(properties, ROWS, defaults.rows()),
                    readInt(properties, COLUMNS, defaults.columns()),
                    readInt(properties, MINES, defaults.mines()));
        } catch (IllegalArgumentException e) {
            LOGGER.log(System.Logger.Level.WARNING, "Invalid board in " + file + ", using the default one: "
                    + e.getMessage());
            return defaults;
        }
    }

    private static int readInt(Properties properties, String key, int defaultValue) {
        String value = properties.getProperty(key);
        return value == null ? defaultValue : Integer.parseInt(value.trim());
    }

    public void save(Settings settings) throws IOException {
        Properties properties = new Properties();
        properties.setProperty(ROWS, String.valueOf(settings.config().rows()));
        properties.setProperty(COLUMNS, String.valueOf(settings.config().columns()));
        properties.setProperty(MINES, String.valueOf(settings.config().mines()));
        properties.setProperty(LANGUAGE, settings.language().code());

        Files.createDirectories(file.toAbsolutePath().getParent());
        try (Writer writer = Files.newBufferedWriter(file)) {
            properties.store(writer, "Minesweeper settings");
        }
    }
}
