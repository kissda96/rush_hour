package hu.david.rushhour.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public final class GameState {

    private final int rows;
    private final int cols;
    private final Map<String, Position> exits;
    private final List<Vehicle> vehicles;

    @JsonCreator
    public GameState(
            @JsonProperty("rows") int rows,
            @JsonProperty("cols") int cols,
            @JsonProperty("exits") Map<String, Position> exits,
            @JsonProperty("vehicles") List<Vehicle> vehicles) {
        this.rows = rows;
        this.cols = cols;
        this.exits = exits == null
                ? Collections.emptyMap()
                : Collections.unmodifiableMap(new HashMap<>(exits));
        this.vehicles = vehicles == null
                ? Collections.emptyList()
                : List.copyOf(vehicles);
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public Map<String, Position> getExits() {
        return exits;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public GameState withVehicles(List<Vehicle> updatedVehicles) {
        return new GameState(rows, cols, exits, updatedVehicles);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof GameState gameState)) {
            return false;
        }
        return rows == gameState.rows
                && cols == gameState.cols
                && Objects.equals(exits, gameState.exits)
                && Objects.equals(vehicles, gameState.vehicles);
    }

    @Override
    public int hashCode() {
        return Objects.hash(rows, cols, exits, vehicles);
    }
}