package hu.david.rushhour.service;

import hu.david.rushhour.model.GameState;
import hu.david.rushhour.model.Move;
import hu.david.rushhour.model.Orientation;
import hu.david.rushhour.model.Position;
import hu.david.rushhour.model.Vehicle;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

public class BoardService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BoardService.class);

    public GameState createDefaultState() {
        Map<String, Position> exits = Map.of(
                "A", new Position(2, 11),
                "B", new Position(3, 0)
        );
        List<Vehicle> vehicles = List.of(
                new Vehicle("A", 2, 1, 2, Orientation.HORIZONTAL),
                new Vehicle("B", 3, 9, 2, Orientation.HORIZONTAL),
                new Vehicle("C", 1, 4, 3, Orientation.VERTICAL),
                new Vehicle("D", 2, 7, 3, Orientation.VERTICAL),
                new Vehicle("E", 0, 6, 2, Orientation.HORIZONTAL),
                new Vehicle("F", 4, 3, 3, Orientation.HORIZONTAL),
                new Vehicle("G", 0, 10, 3, Orientation.VERTICAL),
                new Vehicle("H", 3, 2, 2, Orientation.VERTICAL)
        );
        return new GameState(6, 12, exits, vehicles);
    }

    public boolean isValidMove(GameState state, Move move) {
        if (move == null || move.getDistance() == 0) {
            return false;
        }
        Optional<Vehicle> targetOpt = findVehicle(state, move.getVehicleId());
        if (targetOpt.isEmpty()) {
            return false;
        }

        Vehicle target = targetOpt.get();
        Set<Position> occupiedByOthers = getOccupiedPositionsExcluding(state, target.getId());

        int step = move.getDistance() > 0 ? 1 : -1;
        int steps = Math.abs(move.getDistance());

        for (int s = 1; s <= steps; s++) {
            Vehicle intermediate = target.move(step * s);
            for (Position pos : intermediate.getOccupiedPositions()) {
                if (pos.getRow() < 0 || pos.getRow() >= state.getRows()
                        || pos.getCol() < 0 || pos.getCol() >= state.getCols()) {
                    return false;
                }
                if (occupiedByOthers.contains(pos)) {
                    return false;
                }
            }
        }
        return true;
    }

    public GameState applyMove(GameState state, Move move) {
        if (!isValidMove(state, move)) {
            LOGGER.warn("Ervenytelen lepes kiserlet: {}", move);
            throw new IllegalArgumentException("Ervenytelen lepes: " + move);
        }

        List<Vehicle> updated = new ArrayList<>();
        for (Vehicle v : state.getVehicles()) {
            if (v.getId().equalsIgnoreCase(move.getVehicleId())) {
                updated.add(v.move(move.getDistance()));
            } else {
                updated.add(v);
            }
        }
        LOGGER.info("Lepes vegrehajtva: {}", move);
        return state.withVehicles(updated);
    }

    public List<Move> getValidMovesForVehicle(GameState state, Vehicle vehicle) {
        List<Move> validMoves = new ArrayList<>();
        int maxRange = vehicle.getOrientation() == Orientation.HORIZONTAL
                ? state.getCols()
                : state.getRows();

        for (int dist = -maxRange; dist <= maxRange; dist++) {
            if (dist == 0) {
                continue;
            }
            Move candidate = new Move(vehicle.getId(), dist);
            if (isValidMove(state, candidate)) {
                validMoves.add(candidate);
            }
        }
        return validMoves;
    }

    public Optional<String> checkWinner(GameState state) {
        for (Map.Entry<String, Position> entry : state.getExits().entrySet()) {
            String heroId = entry.getKey();
            Position exitPos = entry.getValue();
            Optional<Vehicle> heroOpt = findVehicle(state, heroId);
            if (heroOpt.isPresent() && heroOpt.get().getOccupiedPositions().contains(exitPos)) {
                LOGGER.info("Gyoztes detektalva: {}", heroId);
                return Optional.of(heroId);
            }
        }
        return Optional.empty();
    }

    public String renderBoard(GameState state) {
        char[][] grid = new char[state.getRows()][state.getCols()];
        for (int r = 0; r < state.getRows(); r++) {
            for (int c = 0; c < state.getCols(); c++) {
                grid[r][c] = '.';
            }
        }
        for (Vehicle v : state.getVehicles()) {
            char symbol = v.getId().charAt(0);
            for (Position pos : v.getOccupiedPositions()) {
                grid[pos.getRow()][pos.getCol()] = symbol;
            }
        }

        StringBuilder sb = new StringBuilder();
        sb.append("    ");
        for (int c = 0; c < state.getCols(); c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append(System.lineSeparator());

        for (int r = 0; r < state.getRows(); r++) {
            sb.append(String.format("%2d |", r + 1));
            for (int c = 0; c < state.getCols(); c++) {
                sb.append(grid[r][c]).append(' ');
            }
            sb.append(getRowExitHint(state, r));
            sb.append(System.lineSeparator());
        }
        return sb.toString();
    }

    private String getRowExitHint(GameState state, int row) {
        StringBuilder hint = new StringBuilder();
        for (Map.Entry<String, Position> entry : state.getExits().entrySet()) {
            if (entry.getValue().getRow() == row) {
                char colLetter = (char) ('a' + entry.getValue().getCol());
                hint.append(" [Kijarat ").append(entry.getKey()).append(": ")
                        .append(colLetter).append(row + 1).append("]");
            }
        }
        return hint.toString();
    }

    private Optional<Vehicle> findVehicle(GameState state, String vehicleId) {
        return state.getVehicles().stream()
                .filter(v -> v.getId().equalsIgnoreCase(vehicleId))
                .findFirst();
    }

    private Set<Position> getOccupiedPositionsExcluding(GameState state, String excludedId) {
        Set<Position> occupied = new HashSet<>();
        for (Vehicle v : state.getVehicles()) {
            if (!v.getId().equalsIgnoreCase(excludedId)) {
                occupied.addAll(v.getOccupiedPositions());
            }
        }
        return occupied;
    }
}