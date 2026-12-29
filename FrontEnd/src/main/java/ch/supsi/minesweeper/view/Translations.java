package ch.supsi.minesweeper.view;

import ch.supsi.minesweeper.storage.Language;

import java.text.MessageFormat;
import java.util.ResourceBundle;
import java.util.ResourceBundle.Control;

/** Texts of the user interface in one language. */
record Translations(ResourceBundle bundle) {

    static Translations of(Language language) {
        return new Translations(ResourceBundle.getBundle("text", language.locale(),
                Control.getNoFallbackControl(Control.FORMAT_PROPERTIES)));
    }

    String get(String key, Object... arguments) {
        String text = bundle.getString(key);
        return arguments.length == 0 ? text : MessageFormat.format(text, arguments);
    }
}
