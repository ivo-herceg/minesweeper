package ch.supsi.minesweeper;

import ch.supsi.minesweeper.controller.GameController;
import ch.supsi.minesweeper.view.MainWindow;
import javafx.application.Application;
import javafx.stage.Stage;

import java.nio.file.Path;

public class MinesweeperApp extends Application {

    @Override
    public void start(Stage stage) {
        GameController controller = new GameController(Path.of(System.getProperty("user.home"), "MineSweeper"));
        controller.start(new MainWindow(stage, controller));
        stage.show();
    }
}
