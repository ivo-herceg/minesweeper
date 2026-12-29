package ch.supsi.minesweeper.view;

import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.SeparatorMenuItem;

import java.util.LinkedHashMap;
import java.util.Map;

/** The menu bar. */
final class MainMenu extends MenuBar {

    /** Each entry with the key of its text. */
    private final Map<MenuItem, String> textKeys = new LinkedHashMap<>();
    private final MenuItem save;
    private final MenuItem saveAs;

    MainMenu(MainWindow window) {
        save = item("menu.save", window::save);
        saveAs = item("menu.saveAs", window::saveAs);
        getMenus().addAll(
                menu("menu.file",
                        item("menu.new", window::newGame),
                        item("menu.open", window::open),
                        new SeparatorMenuItem(),
                        save,
                        saveAs,
                        new SeparatorMenuItem(),
                        item("menu.quit", window::quit)),
                menu("menu.edit",
                        item("menu.preferences", window::showPreferences)),
                menu("menu.help",
                        item("menu.guide", window::showGuide),
                        item("menu.about", window::showAbout)));
    }

    void translate(Translations texts) {
        textKeys.forEach((item, key) -> item.setText(texts.get(key)));
    }

    void setSaveEnabled(boolean enabled) {
        save.setDisable(!enabled);
        saveAs.setDisable(!enabled);
    }

    private Menu menu(String textKey, MenuItem... items) {
        Menu menu = new Menu();
        menu.getItems().addAll(items);
        textKeys.put(menu, textKey);
        return menu;
    }

    private MenuItem item(String textKey, Runnable action) {
        MenuItem item = new MenuItem();
        item.setOnAction(event -> action.run());
        textKeys.put(item, textKey);
        return item;
    }
}
