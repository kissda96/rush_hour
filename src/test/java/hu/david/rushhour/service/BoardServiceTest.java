package hu.david.rushhour.service;

import hu.david.rushhour.model.*;
import hu.david.rushhour.model.GameState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BoardServiceTest {

    private BoardService boardService;

    @BeforeEach
    void setUp() {
        boardService = new BoardService();
    }

    @Test
    void defaultStateShouldBeValidAndRenderable() {
        GameState state = boardService.createDefaultState();
        assertEquals(6, state.getRows());
        assertEquals(12, state.getCols());
        String rendered = boardService.renderBoard(state);
        assertTrue(rendered.contains("A"));
        assertTrue(rendered.contains("B"));
    }

    @Test
    void shouldAllowValidLongMoveAndRejectCollisionOrJump() {
        GameState state = new GameState(
                6,
                12,
                Map.of("A", new Position(2, 11)),
                List.of(
                        new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL),
                        new Vehicle("C", 1, 5, 3, Orientation.VERTICAL)
                )
        );

        assertTrue(boardService.isValidMove(state, new Move("A", 2)));
        assertFalse(boardService.isValidMove(state, new Move("A", 3)));
        assertFalse(boardService.isValidMove(state, new Move("A", 5)));
        assertFalse(boardService.isValidMove(state, new Move("A", -2)));
        assertFalse(boardService.isValidMove(state, new Move("A", 0)));
        assertFalse(boardService.isValidMove(state, new Move("X", 1)));
    }

    @Test
    void shouldApplyMoveAndDetectWinForAAndB() {
        GameState state = new GameState(
                6,
                12,
                Map.of("A", new Position(2, 11), "B", new Position(3, 0)),
                List.of(
                        new Vehicle("A", 2, 8, 2, Orientation.HORIZONTAL),
                        new Vehicle("B", 3, 2, 2, Orientation.HORIZONTAL)
                )
        );

        assertTrue(boardService.checkWinner(state).isEmpty());

        GameState afterA = boardService.applyMove(state, new Move("A", 2));
        assertEquals(Optional.of("A"), boardService.checkWinner(afterA));

        GameState afterB = boardService.applyMove(state, new Move("B", -2));
        assertEquals(Optional.of("B"), boardService.checkWinner(afterB));

        assertThrows(IllegalArgumentException.class,
                () -> boardService.applyMove(state, new Move("A", 10)));
    }

    @Test
    void shouldMoveVerticalVehiclesSafely() {
        GameState state = new GameState(
                6,
                12,
                Map.of(),
                List.of(
                        new Vehicle("V", 1, 3, 2, Orientation.VERTICAL),
                        new Vehicle("H", 4, 2, 3, Orientation.HORIZONTAL)
                )
        );

        assertTrue(boardService.isValidMove(state, new Move("V", 1)));
        assertFalse(boardService.isValidMove(state, new Move("V", 2)));

        GameState moved = boardService.applyMove(state, new Move("V", -1));
        assertEquals(0, moved.getVehicles().getFirst().getRow());
    }
}