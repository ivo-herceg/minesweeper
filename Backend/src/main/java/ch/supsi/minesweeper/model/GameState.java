package ch.supsi.minesweeper.model;

public enum GameState {
    /** The board is untouched: the mines are placed on the first move. */
    READY,
    PLAYING,
    WON,
    LOST;

    public boolean isOver() {
        return this == WON || this == LOST;
    }
}
