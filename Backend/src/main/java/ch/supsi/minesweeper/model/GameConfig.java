package ch.supsi.minesweeper.model;

/** Size of the board and number of mines on it. */
public record GameConfig(int rows, int columns, int mines) {

    public static final int MIN_SIZE = 8;
    public static final int MAX_ROWS = 24;
    public static final int MAX_COLUMNS = 30;

    public GameConfig {
        if (rows < MIN_SIZE || rows > MAX_ROWS) {
            throw new IllegalArgumentException("Rows must be between " + MIN_SIZE + " and " + MAX_ROWS + ": " + rows);
        }
        if (columns < MIN_SIZE || columns > MAX_COLUMNS) {
            throw new IllegalArgumentException(
                    "Columns must be between " + MIN_SIZE + " and " + MAX_COLUMNS + ": " + columns);
        }
        if (mines < 1 || mines > maxMines(rows, columns)) {
            throw new IllegalArgumentException(
                    "Mines must be between 1 and " + maxMines(rows, columns) + ": " + mines);
        }
    }

    /** At least one cell must be free, otherwise the first move could not be safe. */
    public static int maxMines(int rows, int columns) {
        return rows * columns - 1;
    }
}
