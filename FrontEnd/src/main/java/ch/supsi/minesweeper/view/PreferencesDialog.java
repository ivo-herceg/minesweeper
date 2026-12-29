package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.model.Difficulty;
import ch.supsi.minesweeper.model.GameConfig;
import ch.supsi.minesweeper.storage.Language;
import ch.supsi.minesweeper.storage.Settings;
import javafx.beans.binding.Bindings;
import javafx.beans.binding.BooleanBinding;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.GridPane;
import javafx.util.StringConverter;

/** Lets the user choose the board and the language. */
final class PreferencesDialog extends Dialog<Settings> {

    /** An entry of the list of boards; the custom one has no difficulty. */
    private record BoardChoice(Difficulty difficulty, String name) {
        @Override
        public String toString() {
            return name;
        }
    }

    private final ComboBox<BoardChoice> board = new ComboBox<>();
    private final ComboBox<Language> language = new ComboBox<>();
    private final Spinner<Integer> rows;
    private final Spinner<Integer> columns;
    private final Spinner<Integer> mines;

    PreferencesDialog(Settings settings, Translations texts) {
        GameConfig config = settings.config();
        rows = spinner(GameConfig.MIN_SIZE, GameConfig.MAX_ROWS, config.rows());
        columns = spinner(GameConfig.MIN_SIZE, GameConfig.MAX_COLUMNS, config.columns());
        mines = spinner(1, GameConfig.maxMines(config.rows(), config.columns()), config.mines());
        rows.valueProperty().addListener(observable -> updateMaxMines());
        columns.valueProperty().addListener(observable -> updateMaxMines());
        language.getItems().addAll(Language.values());
        language.setValue(settings.language());
        fillBoards(config, texts);

        setTitle(texts.get("preferences.title"));
        setHeaderText(null);
        getDialogPane().setContent(createForm(texts));
        ButtonType ok = new ButtonType(texts.get("button.ok"), ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType(texts.get("button.cancel"), ButtonData.CANCEL_CLOSE);
        getDialogPane().getButtonTypes().addAll(ok, cancel);
        setResultConverter(button -> button == ok ? readSettings() : null);
    }

    private void fillBoards(GameConfig config, Translations texts) {
        for (Difficulty difficulty : Difficulty.values()) {
            board.getItems().add(new BoardChoice(difficulty, texts.get("difficulty." + difficulty.name())));
        }
        BoardChoice custom = new BoardChoice(null, texts.get("difficulty.custom"));
        board.getItems().add(custom);

        Difficulty current = Difficulty.of(config).orElse(null);
        board.getItems().stream()
                .filter(choice -> choice.difficulty() == current)
                .forEach(board::setValue);
        board.valueProperty().addListener((observable, oldChoice, newChoice) -> {
            if (newChoice.difficulty() != null) {
                showConfig(newChoice.difficulty().config());
            }
        });

        BooleanBinding isPreset = Bindings.createBooleanBinding(
                () -> board.getValue().difficulty() != null, board.valueProperty());
        rows.disableProperty().bind(isPreset);
        columns.disableProperty().bind(isPreset);
        mines.disableProperty().bind(isPreset);
    }

    private void showConfig(GameConfig config) {
        rows.getValueFactory().setValue(config.rows());
        columns.getValueFactory().setValue(config.columns());
        mines.getValueFactory().setValue(config.mines());
    }

    private void updateMaxMines() {
        ((IntegerSpinnerValueFactory) mines.getValueFactory())
                .setMax(GameConfig.maxMines(rows.getValue(), columns.getValue()));
    }

    private Settings readSettings() {
        rows.commitValue();
        columns.commitValue();
        mines.commitValue();
        return new Settings(
                new GameConfig(rows.getValue(), columns.getValue(), mines.getValue()),
                language.getValue());
    }

    private GridPane createForm(Translations texts) {
        GridPane form = new GridPane();
        form.setHgap(16);
        form.setVgap(10);
        addField(form, 0, texts.get("preferences.board"), board);
        addField(form, 1, texts.get("preferences.rows"), rows);
        addField(form, 2, texts.get("preferences.columns"), columns);
        addField(form, 3, texts.get("preferences.mines"), mines);
        addField(form, 4, texts.get("preferences.language"), language);
        form.add(new Label(texts.get("preferences.note")), 0, 5, 2, 1);
        return form;
    }

    private static void addField(GridPane form, int row, String name, Control field) {
        Label label = new Label(name);
        label.setLabelFor(field);
        field.setPrefWidth(180);
        form.addRow(row, label, field);
    }

    private static Spinner<Integer> spinner(int min, int max, int value) {
        Spinner<Integer> spinner = new Spinner<>(min, max, value);
        spinner.setEditable(true);
        spinner.getEditor().setTextFormatter(new TextFormatter<>(
                change -> change.getControlNewText().matches("\\d{0,3}") ? change : null));
        spinner.getValueFactory().setConverter(new StringConverter<>() {
            @Override
            public String toString(Integer number) {
                return String.valueOf(number);
            }

            @Override
            public Integer fromString(String text) {
                return text.isEmpty() ? spinner.getValue() : Integer.valueOf(text);
            }
        });
        spinner.focusedProperty().addListener((observable, wasFocused, isFocused) -> {
            if (!isFocused) {
                spinner.commitValue();
            }
        });
        return spinner;
    }
}
