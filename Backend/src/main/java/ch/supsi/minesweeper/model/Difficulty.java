package ch.supsi.minesweeper.model;

import java.util.Arrays;
import java.util.Optional;

/** The three classic boards. */
public enum Difficulty {
    BEGINNER(new GameConfig(9, 9, 10)),
    INTERMEDIATE(new GameConfig(16, 16, 40)),
    EXPERT(new GameConfig(16, 30, 99));

    private final GameConfig config;

    Difficulty(GameConfig config) {
        this.config = config;
    }

    public GameConfig config() {
        return config;
    }

    /** The preset matching the given board, or empty if it is a custom one. */
    public static Optional<Difficulty> of(GameConfig config) {
        return Arrays.stream(values()).filter(difficulty -> difficulty.config.equals(config)).findFirst();
    }
}
