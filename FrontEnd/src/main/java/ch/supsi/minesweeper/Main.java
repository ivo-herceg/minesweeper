package ch.supsi.minesweeper;

import javafx.application.Application;

/** JavaFX refuses to start from a plain jar if the main class extends {@link Application}. */
public final class Main {

    private Main() {
    }

    public static void main(String[] args) {
        Application.launch(MinesweeperApp.class, args);
    }
}
