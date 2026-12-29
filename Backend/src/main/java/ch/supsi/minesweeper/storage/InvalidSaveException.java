package ch.supsi.minesweeper.storage;

import java.io.IOException;

/** The file exists but does not contain a game that can be continued. */
public class InvalidSaveException extends IOException {

    public InvalidSaveException(String message, Throwable cause) {
        super(message, cause);
    }
}
