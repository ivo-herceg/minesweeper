package ch.supsi.minesweeper.model;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;
import java.util.Objects;
import java.util.Random;

/**
 * Rules and state of a single game. It knows nothing about the user interface.
 */
public final class Game {

    // Symbols used by toRows() and fromRows().
    private static final char HIDDEN = '.';
    private static final char HIDDEN_MINE = '*';
    private static final char FLAGGED = 'f';
    private static final char FLAGGED_MINE = 'F';
    private static final char REVEALED = 'o';

    private record Position(int row, int column) {
    }

    private final GameConfig config;
    private final Cell[][] cells;
    private final Random random;

    private GameState state = GameState.READY;
    private int hiddenSafeCells;
    private int flags;
    private int elapsedSeconds;

    public Game(GameConfig config) {
        this(config, new Random());
    }

    public Game(GameConfig config, Random random) {
        this.config = Objects.requireNonNull(config);
        this.random = Objects.requireNonNull(random);
        this.cells = new Cell[config.rows()][config.columns()];
        for (Cell[] row : cells) {
            for (int column = 0; column < row.length; column++) {
                row[column] = new Cell();
            }
        }
        this.hiddenSafeCells = config.rows() * config.columns() - config.mines();
    }

    public GameConfig config() {
        return config;
    }

    public GameState state() {
        return state;
    }

    public Cell cell(int row, int column) {
        return cells[row][column];
    }

    /** Mines still to be flagged. Negative when there are more flags than mines. */
    public int remainingMines() {
        return config.mines() - flags;
    }

    public int elapsedSeconds() {
        return elapsedSeconds;
    }

    /** Advances the clock by one second; it only runs while the game is being played. */
    public void tick() {
        if (state == GameState.PLAYING) {
            elapsedSeconds++;
        }
    }

    /**
     * Opens a cell. On a cell that is already open, opens its neighbours instead,
     * provided that as many flags as the number shown have been placed around it.
     */
    public void open(int row, int column) {
        Cell cell = cells[row][column];
        if (state.isOver() || cell.isFlagged()) {
            return;
        }
        if (state == GameState.READY) {
            placeMines(row, column);
            state = GameState.PLAYING;
        }

        if (!cell.isRevealed()) {
            reveal(new Position(row, column));
        } else if (cell.adjacentMines() == countFlagsAround(row, column)) {
            neighbours(row, column).forEach(this::reveal);
        }

        if (state == GameState.PLAYING && hiddenSafeCells == 0) {
            win();
        }
    }

    public void toggleFlag(int row, int column) {
        Cell cell = cells[row][column];
        if (state.isOver() || cell.isRevealed()) {
            return;
        }
        cell.setFlagged(!cell.isFlagged());
        flags += cell.isFlagged() ? 1 : -1;
    }

    /** Reveals a cell and, when it has no mines around, the whole empty area it belongs to. */
    private void reveal(Position start) {
        Deque<Position> toReveal = new ArrayDeque<>();
        toReveal.push(start);
        while (!toReveal.isEmpty()) {
            Position position = toReveal.pop();
            Cell cell = cells[position.row()][position.column()];
            if (cell.isRevealed() || cell.isFlagged()) {
                continue;
            }
            cell.reveal();
            if (cell.isMine()) {
                state = GameState.LOST;
                continue;
            }
            hiddenSafeCells--;
            if (cell.adjacentMines() == 0) {
                neighbours(position.row(), position.column()).forEach(toReveal::push);
            }
        }
    }

    private void win() {
        state = GameState.WON;
        for (Cell[] row : cells) {
            for (Cell cell : row) {
                cell.setFlagged(cell.isMine());
            }
        }
        flags = config.mines();
    }

    /**
     * Places the mines away from the first opened cell. Its neighbours are kept free too,
     * unless the board is so crowded that there is not enough room elsewhere.
     */
    private void placeMines(int firstRow, int firstColumn) {
        List<Position> candidates = positionsOutside(firstRow, firstColumn, 1);
        if (candidates.size() < config.mines()) {
            candidates = positionsOutside(firstRow, firstColumn, 0);
        }
        Collections.shuffle(candidates, random);
        for (Position position : candidates.subList(0, config.mines())) {
            cells[position.row()][position.column()].placeMine();
        }
        countAdjacentMines();
    }

    private List<Position> positionsOutside(int centerRow, int centerColumn, int distance) {
        List<Position> positions = new ArrayList<>();
        for (int row = 0; row < config.rows(); row++) {
            for (int column = 0; column < config.columns(); column++) {
                if (Math.abs(row - centerRow) > distance || Math.abs(column - centerColumn) > distance) {
                    positions.add(new Position(row, column));
                }
            }
        }
        return positions;
    }

    private void countAdjacentMines() {
        for (int row = 0; row < config.rows(); row++) {
            for (int column = 0; column < config.columns(); column++) {
                int mines = 0;
                for (Position neighbour : neighbours(row, column)) {
                    if (cells[neighbour.row()][neighbour.column()].isMine()) {
                        mines++;
                    }
                }
                cells[row][column].setAdjacentMines(mines);
            }
        }
    }

    private int countFlagsAround(int row, int column) {
        int count = 0;
        for (Position neighbour : neighbours(row, column)) {
            if (cells[neighbour.row()][neighbour.column()].isFlagged()) {
                count++;
            }
        }
        return count;
    }

    private List<Position> neighbours(int row, int column) {
        List<Position> neighbours = new ArrayList<>(8);
        for (int r = Math.max(0, row - 1); r <= Math.min(config.rows() - 1, row + 1); r++) {
            for (int c = Math.max(0, column - 1); c <= Math.min(config.columns() - 1, column + 1); c++) {
                if (r != row || c != column) {
                    neighbours.add(new Position(r, c));
                }
            }
        }
        return neighbours;
    }

    /** Describes the board as text, one string per row. See {@link #fromRows}. */
    public List<String> toRows() {
        List<String> rows = new ArrayList<>(config.rows());
        for (Cell[] row : cells) {
            StringBuilder text = new StringBuilder(row.length);
            for (Cell cell : row) {
                if (cell.isRevealed()) {
                    text.append(REVEALED);
                } else if (cell.isFlagged()) {
                    text.append(cell.isMine() ? FLAGGED_MINE : FLAGGED);
                } else {
                    text.append(cell.isMine() ? HIDDEN_MINE : HIDDEN);
                }
            }
            rows.add(text.toString());
        }
        return rows;
    }

    /**
     * Rebuilds a game in progress from the text produced by {@link #toRows}.
     *
     * @throws IllegalArgumentException if the text does not describe a game that can be continued
     */
    public static Game fromRows(List<String> rows, int elapsedSeconds) {
        if (rows == null || rows.isEmpty() || rows.stream().anyMatch(Objects::isNull) || elapsedSeconds < 0) {
            throw new IllegalArgumentException("Incomplete game");
        }
        int columns = rows.get(0).length();
        if (rows.stream().anyMatch(row -> row.length() != columns)) {
            throw new IllegalArgumentException("Rows of different length");
        }
        int mines = (int) rows.stream().flatMapToInt(String::chars)
                .filter(symbol -> symbol == HIDDEN_MINE || symbol == FLAGGED_MINE)
                .count();

        Game game = new Game(new GameConfig(rows.size(), columns, mines));
        for (int row = 0; row < rows.size(); row++) {
            for (int column = 0; column < columns; column++) {
                game.restoreCell(game.cells[row][column], rows.get(row).charAt(column));
            }
        }
        if (game.hiddenSafeCells == 0) {
            throw new IllegalArgumentException("The game is already over");
        }
        game.countAdjacentMines();
        game.elapsedSeconds = elapsedSeconds;
        game.state = GameState.PLAYING;
        return game;
    }

    private void restoreCell(Cell cell, char symbol) {
        switch (symbol) {
            case HIDDEN -> { }
            case HIDDEN_MINE -> cell.placeMine();
            case FLAGGED -> {
                cell.setFlagged(true);
                flags++;
            }
            case FLAGGED_MINE -> {
                cell.placeMine();
                cell.setFlagged(true);
                flags++;
            }
            case REVEALED -> {
                cell.reveal();
                hiddenSafeCells--;
            }
            default -> throw new IllegalArgumentException("Unknown symbol: " + symbol);
        }
    }
}
