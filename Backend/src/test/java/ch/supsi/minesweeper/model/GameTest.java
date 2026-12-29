package ch.supsi.minesweeper.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GameTest {

    /** Two mines in the top left corner, the rest of the board is free. */
    private static final List<String> TWO_MINES = List.of(
            "*.......",
            ".*......",
            "........",
            "........",
            "........",
            "........",
            "........",
            "........");

    private static Game twoMines() {
        return Game.fromRows(TWO_MINES, 0);
    }

    private static long count(Game game, char symbol) {
        return String.join("", game.toRows()).chars().filter(c -> c == symbol).count();
    }

    @ParameterizedTest
    @EnumSource(Difficulty.class)
    void firstMoveOpensAnEmptyAreaAndPlacesAllTheMines(Difficulty difficulty) {
        for (int seed = 0; seed < 200; seed++) {
            Game game = new Game(difficulty.config(), new Random(seed));
            game.open(4, 4);
            assertEquals(0, game.cell(4, 4).adjacentMines());
            assertTrue(game.cell(3, 3).isRevealed());
            assertEquals(difficulty.config().mines(), count(game, '*'));
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {1, 60, 72, 73, 80})
    void firstMoveIsNeverALoss(int mines) {
        for (int seed = 0; seed < 200; seed++) {
            Game game = new Game(new GameConfig(9, 9, mines), new Random(seed));
            game.open(0, 0);
            assertTrue(game.state() == GameState.PLAYING || game.state() == GameState.WON);
        }
    }

    @Test
    void countsTheMinesAroundEachCell() {
        Game game = twoMines();
        assertEquals(2, game.cell(0, 1).adjacentMines());
        assertEquals(1, game.cell(2, 2).adjacentMines());
        assertEquals(0, game.cell(3, 3).adjacentMines());
    }

    @Test
    void openingAnEmptyCellRevealsTheWholeAreaUpToTheNumbers() {
        Game game = twoMines();
        game.open(7, 7);
        assertTrue(game.cell(2, 2).isRevealed());
        assertFalse(game.cell(0, 1).isRevealed());
        assertFalse(game.cell(1, 0).isRevealed());
        assertEquals(GameState.PLAYING, game.state());
    }

    @Test
    void openingAMineLosesEvenOnTheFirstClick() {
        Game game = twoMines();
        game.open(0, 0);
        assertEquals(GameState.LOST, game.state());
    }

    @Test
    void openingEverySafeCellWinsAndFlagsTheMines() {
        Game game = twoMines();
        game.open(7, 7);
        game.open(0, 1);
        game.open(1, 0);
        assertEquals(GameState.WON, game.state());
        assertTrue(game.cell(0, 0).isFlagged());
        assertEquals(0, game.remainingMines());
    }

    @Test
    void nothingChangesAfterTheEnd() {
        Game game = twoMines();
        game.open(0, 0);
        List<String> board = game.toRows();
        game.open(7, 7);
        game.toggleFlag(5, 5);
        game.tick();
        assertEquals(board, game.toRows());
        assertEquals(0, game.elapsedSeconds());
    }

    @Test
    void flagsProtectTheCellAndUpdateTheCounter() {
        Game game = twoMines();
        game.toggleFlag(0, 0);
        assertEquals(1, game.remainingMines());
        game.open(0, 0);
        assertEquals(GameState.PLAYING, game.state());
        game.toggleFlag(0, 0);
        assertEquals(2, game.remainingMines());
    }

    @Test
    void openingANumberWithAllItsFlagsRevealsTheNeighbours() {
        Game game = twoMines();
        game.open(2, 2);
        game.open(2, 2);
        assertFalse(game.cell(3, 3).isRevealed(), "no flags yet");
        game.toggleFlag(1, 1);
        game.open(2, 2);
        assertTrue(game.cell(3, 3).isRevealed());
    }

    @Test
    void openingANumberWithAWrongFlagLoses() {
        Game game = twoMines();
        game.open(2, 2);
        game.toggleFlag(1, 2);
        game.open(2, 2);
        assertEquals(GameState.LOST, game.state());
    }

    @Test
    void theClockRunsOnlyWhilePlaying() {
        Game game = new Game(Difficulty.BEGINNER.config());
        game.tick();
        assertEquals(0, game.elapsedSeconds());
        game.open(0, 0);
        game.tick();
        assertEquals(1, game.elapsedSeconds());
    }

    @Test
    void rejectsBoardsThatCannotBeContinued() {
        assertThrows(IllegalArgumentException.class, () -> Game.fromRows(null, 0));
        assertThrows(IllegalArgumentException.class, () -> Game.fromRows(List.of("*."), 0));
        assertThrows(IllegalArgumentException.class, () -> Game.fromRows(TWO_MINES, -1));
        assertThrows(IllegalArgumentException.class,
                () -> Game.fromRows(TWO_MINES.stream().map(row -> row.replace('*', '?')).toList(), 0));
        assertThrows(IllegalArgumentException.class,
                () -> Game.fromRows(TWO_MINES.stream().map(row -> row.replace('.', 'o')).toList(), 0));
    }
}
