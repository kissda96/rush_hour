package hu.david.rushhour.service;

import hu.david.rushhour.model.GameState;
import hu.david.rushhour.model.Move;
import hu.david.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;

public class AIPlayer {

    private static final Logger LOGGER = LoggerFactory.getLogger(AIPlayer.class);

    private final BoardService boardService;
    private final Random random;

    public AIPlayer(BoardService boardService) {
        this(boardService, new Random());
    }

    public AIPlayer(BoardService boardService, Random random) {
        this.boardService = boardService;
        this.random = random;
    }

    public Optional<Move> chooseMove(GameState state) {
        List<Vehicle> candidates = new ArrayList<>(state.getVehicles());
        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        Collections.shuffle(candidates, random);
        for (Vehicle candidate : candidates) {
            List<Move> validMoves = boardService.getValidMovesForVehicle(state, candidate);
            if (!validMoves.isEmpty()) {
                Move chosen = validMoves.get(random.nextInt(validMoves.size()));
                LOGGER.info("AI valasztott lepese: {}", chosen);
                return Optional.of(chosen);
            }
        }
        LOGGER.warn("AI nem talalt ervenyes lepest egyetlen jarmure sem.");
        return Optional.empty();
    }
}