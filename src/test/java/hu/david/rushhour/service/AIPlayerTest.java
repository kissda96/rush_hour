package hu.david.rushhour.service;

import hu.david.rushhour.model.GameState;
import hu.david.rushhour.model.Move;
import hu.david.rushhour.model.Orientation;
import hu.david.rushhour.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AIPlayerTest {

    @Mock
    private BoardService mockBoardService;

    @Test
    void shouldSelectValidMoveWhenAvailable() {
        Vehicle v1 = new Vehicle("A", 0, 0, 2, Orientation.HORIZONTAL);
        Vehicle v2 = new Vehicle("B", 2, 2, 2, Orientation.HORIZONTAL);
        GameState state = new GameState(6, 12, Map.of(), List.of(v1, v2));

        when(mockBoardService.getValidMovesForVehicle(state, v1)).thenReturn(List.of());
        when(mockBoardService.getValidMovesForVehicle(state, v2)).thenReturn(List.of(new Move("B", -1)));

        AIPlayer aiPlayer = new AIPlayer(mockBoardService, new Random(42));
        Optional<Move> chosen = aiPlayer.chooseMove(state);

        assertTrue(chosen.isPresent());
        assertEquals(new Move("B", -1), chosen.get());
    }

    @Test
    void shouldReturnEmptyWhenNoMovesExist() {
        GameState emptyState = new GameState(6, 12, Map.of(), List.of());
        AIPlayer aiPlayer = new AIPlayer(new BoardService());
        assertTrue(aiPlayer.chooseMove(emptyState).isEmpty());
    }
}