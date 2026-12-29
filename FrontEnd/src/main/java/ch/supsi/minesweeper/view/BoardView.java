package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.controller.GameController;
import ch.supsi.minesweeper.model.Game;
import ch.supsi.minesweeper.model.GameConfig;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.GridPane;
import javafx.stage.Screen;

/** The grid of cells. */
final class BoardView extends GridPane {

    private static final double MIN_CELL_SIZE = 20;
    private static final double MAX_CELL_SIZE = 36;
    /** Space taken by everything around the cells: window title, menu, header, status line. */
    private static final double OTHER_WIDTH = 60;
    private static final double OTHER_HEIGHT = 250;

    private final CellView[][] cells;

    BoardView(GameConfig config, GameController controller) {
        getStyleClass().add("board");
        setAlignment(Pos.CENTER);

        double size = cellSize(config);
        cells = new CellView[config.rows()][config.columns()];
        for (int row = 0; row < config.rows(); row++) {
            for (int column = 0; column < config.columns(); column++) {
                cells[row][column] = createCell(row, column, size, controller);
                add(cells[row][column], column, row);
            }
        }
    }

    void refresh(Game game) {
        for (int row = 0; row < cells.length; row++) {
            for (int column = 0; column < cells[row].length; column++) {
                cells[row][column].update(game.cell(row, column), game.state());
            }
        }
    }

    /** The largest size that lets the whole board fit on the screen. */
    private static double cellSize(GameConfig config) {
        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        double size = Math.min(
                (screen.getWidth() - OTHER_WIDTH) / config.columns(),
                (screen.getHeight() - OTHER_HEIGHT) / config.rows());
        return Math.floor(Math.max(MIN_CELL_SIZE, Math.min(MAX_CELL_SIZE, size)));
    }

    private static CellView createCell(int row, int column, double size, GameController controller) {
        CellView cell = new CellView(size);
        cell.setOnAction(event -> controller.open(row, column));
        cell.setOnMousePressed(event -> {
            if (event.getButton() == MouseButton.SECONDARY) {
                controller.toggleFlag(row, column);
            }
        });
        return cell;
    }
}
