package ch.supsi.minesweeper.model;

/** A single square of the board. Only {@link Game} can change it. */
public final class Cell {

    private boolean mine;
    private boolean revealed;
    private boolean flagged;
    private int adjacentMines;

    Cell() {
    }

    public boolean isMine() {
        return mine;
    }

    public boolean isRevealed() {
        return revealed;
    }

    public boolean isFlagged() {
        return flagged;
    }

    public int adjacentMines() {
        return adjacentMines;
    }

    void placeMine() {
        mine = true;
    }

    void reveal() {
        revealed = true;
    }

    void setFlagged(boolean flagged) {
        this.flagged = flagged;
    }

    void setAdjacentMines(int adjacentMines) {
        this.adjacentMines = adjacentMines;
    }
}
