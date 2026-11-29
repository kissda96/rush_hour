package hu.david.rushhour.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class Vehicle {

    private final String id;
    private final int row;
    private final int col;
    private final int length;
    private final Orientation orientation;

    @JsonCreator
    public Vehicle(
            @JsonProperty("id") String id,
            @JsonProperty("row") int row,
            @JsonProperty("col") int col,
            @JsonProperty("length") int length,
            @JsonProperty("orientation") Orientation orientation) {
        this.id = Objects.requireNonNull(id, "Az azonosito nem lehet null");
        if (length < 1) {
            throw new IllegalArgumentException("A hossz legalabb 1 kell legyen");
        }
        this.row = row;
        this.col = col;
        this.length = length;
        this.orientation = Objects.requireNonNull(orientation, "Az orientacio nem lehet null");
    }

    public String getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getLength() {
        return length;
    }

    public Orientation getOrientation() {
        return orientation;
    }

    public Vehicle move(int distance) {
        if (orientation == Orientation.HORIZONTAL) {
            return new Vehicle(id, row, col + distance, length, orientation);
        }
        return new Vehicle(id, row + distance, col, length, orientation);
    }

    @JsonIgnore
    public List<Position> getOccupiedPositions() {
        List<Position> positions = new ArrayList<>();
        for (int i = 0; i < length; i++) {
            if (orientation == Orientation.HORIZONTAL) {
                positions.add(new Position(row, col + i));
            } else {
                positions.add(new Position(row + i, col));
            }
        }
        return List.copyOf(positions);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Vehicle vehicle)) {
            return false;
        }
        return row == vehicle.row
                && col == vehicle.col
                && length == vehicle.length
                && Objects.equals(id, vehicle.id)
                && orientation == vehicle.orientation;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, row, col, length, orientation);
    }

    @Override
    public String toString() {
        return "Vehicle{"
                + "id='" + id + '\''
                + ", row=" + row
                + ", col=" + col
                + ", length=" + length
                + ", orientation=" + orientation
                + '}';
    }
}