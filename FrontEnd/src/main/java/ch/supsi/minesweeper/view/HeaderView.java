package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.model.Game;
import ch.supsi.minesweeper.model.GameState;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.BorderPane;

/** Mines left, button for a new game and seconds played. */
final class HeaderView extends BorderPane {

    private static final double FACE_SIZE = 28;

    private final Label mines = counter();
    private final Label time = counter();
    private final Button newGame = new Button();
    private GameState shownState;

    HeaderView(Runnable onNewGame) {
        getStyleClass().add("header");
        newGame.getStyleClass().setAll("new-game");
        newGame.setFocusTraversable(false);
        newGame.setOnAction(event -> onNewGame.run());
        setLeft(mines);
        setCenter(newGame);
        setRight(time);
        setAlignment(mines, Pos.CENTER_LEFT);
        setAlignment(time, Pos.CENTER_RIGHT);
    }

    void translate(Translations texts) {
        newGame.setTooltip(new Tooltip(texts.get("menu.new")));
        newGame.setAccessibleText(texts.get("menu.new"));
        mines.setTooltip(new Tooltip(texts.get("header.minesLeft")));
        time.setTooltip(new Tooltip(texts.get("header.time")));
    }

    void refresh(Game game) {
        mines.setText(String.format("%03d", game.remainingMines()));
        time.setText(String.format("%03d", game.elapsedSeconds()));
        if (game.state() != shownState) {
            shownState = game.state();
            newGame.setGraphic(Icons.face(FACE_SIZE, shownState));
        }
    }

    private static Label counter() {
        Label label = new Label();
        label.getStyleClass().add("counter");
        return label;
    }
}
