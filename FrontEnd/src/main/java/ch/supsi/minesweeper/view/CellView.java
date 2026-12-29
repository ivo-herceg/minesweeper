package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.model.Cell;
import ch.supsi.minesweeper.model.GameState;
import javafx.css.PseudoClass;
import javafx.scene.Node;
import javafx.scene.control.Button;

import java.util.Locale;

/** A cell of the board. */
final class CellView extends Button {

    /** Everything a cell can look like. Each one is also a CSS pseudo-class. */
    private enum Look {
        COVERED, FLAGGED, REVEALED, MINE, DETONATED, WRONG_FLAG;

        private final PseudoClass pseudoClass =
                PseudoClass.getPseudoClass(name().toLowerCase(Locale.ROOT).replace('_', '-'));
    }

    private final double iconSize;
    private Look look = Look.COVERED;

    CellView(double size) {
        iconSize = size * 0.72;
        setFocusTraversable(false);
        getStyleClass().setAll("board-cell");
        setMinSize(size, size);
        setMaxSize(size, size);
        setStyle("-fx-font-size: " + Math.round(size * 0.55) + "px");
    }

    void update(Cell cell, GameState state) {
        Look newLook = lookOf(cell, state);
        if (newLook == look) {
            return;
        }
        pseudoClassStateChanged(look.pseudoClass, false);
        pseudoClassStateChanged(newLook.pseudoClass, true);
        look = newLook;
        setGraphic(iconOf(newLook));
        if (newLook == Look.REVEALED && cell.adjacentMines() > 0) {
            getStyleClass().add("mines-" + cell.adjacentMines());
            setText(String.valueOf(cell.adjacentMines()));
        }
    }

    private static Look lookOf(Cell cell, GameState state) {
        if (cell.isRevealed()) {
            return cell.isMine() ? Look.DETONATED : Look.REVEALED;
        }
        if (cell.isFlagged()) {
            return state == GameState.LOST && !cell.isMine() ? Look.WRONG_FLAG : Look.FLAGGED;
        }
        return state == GameState.LOST && cell.isMine() ? Look.MINE : Look.COVERED;
    }

    private Node iconOf(Look look) {
        return switch (look) {
            case COVERED, REVEALED -> null;
            case FLAGGED -> Icons.flag(iconSize);
            case WRONG_FLAG -> Icons.crossedMine(iconSize);
            case MINE, DETONATED -> Icons.mine(iconSize);
        };
    }
}
