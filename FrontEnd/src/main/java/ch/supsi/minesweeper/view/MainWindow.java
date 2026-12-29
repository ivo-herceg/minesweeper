package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.controller.GameController;
import ch.supsi.minesweeper.controller.GameError;
import ch.supsi.minesweeper.controller.GameView;
import ch.supsi.minesweeper.model.Game;
import ch.supsi.minesweeper.model.GameState;
import ch.supsi.minesweeper.storage.Settings;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.css.PseudoClass;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;
import java.util.Properties;
import java.util.function.Supplier;

/** The window of the game: puts the views together and shows the dialogs. */
public final class MainWindow implements GameView {

    private static final String AUTHORS = "Andre Peiti Ocampo, Christian Riggi, Ivo Herceg";
    private static final String SAVE_EXTENSION = ".json";
    private static final PseudoClass OVER = PseudoClass.getPseudoClass("over");

    private final Stage stage;
    private final GameController controller;
    private final MainMenu menu = new MainMenu(this);
    private final HeaderView header = new HeaderView(this::newGame);
    private final Label status = new Label();
    private final BorderPane root = new BorderPane();
    private final Timeline clock;
    private final PauseTransition temporaryStatus = new PauseTransition(Duration.seconds(4));

    private Translations texts;
    private BoardView board;
    private Game game;
    private GameState shownState;

    public MainWindow(Stage stage, GameController controller) {
        this.stage = stage;
        this.controller = controller;

        clock = new Timeline(new KeyFrame(Duration.seconds(1), event -> controller.tick()));
        clock.setCycleCount(Animation.INDEFINITE);
        temporaryStatus.setOnFinished(event -> showGameStatus());

        status.getStyleClass().add("status");
        status.setWrapText(true);
        status.setMaxWidth(Double.MAX_VALUE);
        // The text wraps to the width of the board instead of making the window wider.
        status.setPrefWidth(0);
        root.setTop(new VBox(menu, header));
        root.setBottom(status);

        Scene scene = new Scene(root);
        scene.getStylesheets().add(stylesheet());
        stage.setScene(scene);
        stage.setResizable(false);
        stage.getIcons().add(Icons.application());
        stage.setOnCloseRequest(event -> {
            if (!confirmQuit()) {
                event.consume();
            }
        });
    }

    // Requests of the controller

    @Override
    public void showGame(Game newGame) {
        game = newGame;
        shownState = null;
        board = new BoardView(game.config(), controller);
        root.setCenter(board);
        refresh(game);
        stage.sizeToScene();
    }

    @Override
    public void refresh(Game game) {
        header.refresh(game);
        board.refresh(game);
        if (game.state() != shownState) {
            shownState = game.state();
            menu.setSaveEnabled(shownState == GameState.PLAYING);
            showGameStatus();
            updateClock();
        }
    }

    @Override
    public void applySettings(Settings settings) {
        texts = Translations.of(settings.language());
        stage.setTitle(texts.get("app.title"));
        menu.translate(texts);
        header.translate(texts);
        if (game != null) {
            showGameStatus();
        }
    }

    @Override
    public void showSaved(Path file) {
        status.setText(texts.get("status.saved", file));
        temporaryStatus.playFromStart();
    }

    @Override
    public void showError(GameError error, Path file) {
        showMessage(texts.get("error.title"), texts.get("error." + error.name(), file));
    }

    // Actions of the menu and of the header

    void newGame() {
        controller.newGame();
    }

    void open() {
        FileChooser chooser = fileChooser();
        Optional.ofNullable(whilePaused(() -> chooser.showOpenDialog(stage)))
                .ifPresent(file -> controller.load(file.toPath()));
    }

    void save() {
        controller.save();
    }

    void saveAs() {
        FileChooser chooser = fileChooser();
        Optional.ofNullable(whilePaused(() -> chooser.showSaveDialog(stage)))
                .map(file -> file.getName().toLowerCase().endsWith(SAVE_EXTENSION)
                        ? file.toPath()
                        : Path.of(file.getPath() + SAVE_EXTENSION))
                .ifPresent(controller::saveAs);
    }

    void quit() {
        if (confirmQuit()) {
            stage.close();
        }
    }

    void showPreferences() {
        show(new PreferencesDialog(controller.settings(), texts)).ifPresent(controller::changeSettings);
    }

    void showGuide() {
        showMessage(texts.get("guide.title"), texts.get("guide.text"));
    }

    void showAbout() {
        Properties build = new Properties();
        try (InputStream input = MainWindow.class.getResourceAsStream("/build.properties")) {
            build.load(input);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        showMessage(texts.get("about.title"),
                texts.get("about.text", build.getProperty("version"), build.getProperty("buildDate"), AUTHORS));
    }

    private boolean confirmQuit() {
        if (!controller.isPlaying()) {
            return true;
        }
        ButtonType quit = new ButtonType(texts.get("menu.quit"), ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(texts.get("button.cancel"), ButtonData.CANCEL_CLOSE);
        Dialog<ButtonType> dialog = messageDialog(texts.get("quit.title"), texts.get("quit.message"), quit, cancel);
        return show(dialog).filter(button -> button == quit).isPresent();
    }

    private void showGameStatus() {
        temporaryStatus.stop();
        status.pseudoClassStateChanged(OVER, game.state().isOver());
        status.setText(switch (game.state()) {
            case READY -> texts.get("status.ready");
            case PLAYING -> texts.get("status.playing");
            case WON -> texts.get("status.won", formatTime(game.elapsedSeconds()));
            case LOST -> texts.get("status.lost");
        });
    }

    static String formatTime(int seconds) {
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }

    // Dialogs

    private void showMessage(String title, String text) {
        show(messageDialog(title, text, new ButtonType(texts.get("button.close"), ButtonData.CANCEL_CLOSE)));
    }

    private static Dialog<ButtonType> messageDialog(String title, String text, ButtonType... buttons) {
        Label label = new Label(text);
        label.setWrapText(true);
        label.setPrefWidth(420);
        Dialog<ButtonType> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(label);
        dialog.getDialogPane().getButtonTypes().addAll(buttons);
        return dialog;
    }

    private <T> Optional<T> show(Dialog<T> dialog) {
        dialog.initOwner(stage);
        dialog.getDialogPane().getStylesheets().add(stylesheet());
        return whilePaused(dialog::showAndWait);
    }

    /** Stops the clock while a dialog covers the board. */
    private <T> T whilePaused(Supplier<T> dialog) {
        clock.pause();
        try {
            return dialog.get();
        } finally {
            updateClock();
        }
    }

    private void updateClock() {
        if (controller.isPlaying()) {
            clock.play();
        } else {
            clock.stop();
        }
    }

    private FileChooser fileChooser() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(texts.get("file.type"), "*" + SAVE_EXTENSION));
        // The chooser fails if the folder does not exist, as before the first save.
        if (Files.isDirectory(controller.dataFolder())) {
            chooser.setInitialDirectory(controller.dataFolder().toFile());
        }
        return chooser;
    }

    private static String stylesheet() {
        return MainWindow.class.getResource("/style.css").toExternalForm();
    }
}
