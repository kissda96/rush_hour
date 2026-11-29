package hu.david.rushhour.model;

import java.util.Objects;

public final class Move {

    private final String vehicleId;
    private final int distance;

    public Move(String vehicleId, int distance) {
        this.vehicleId = Objects.requireNonNull(vehicleId, "Vehicle ID nem lehet null");
        this.distance = distance;
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public int getDistance() {
        return distance;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Move move)) {
            return false;
        }
        return distance == move.distance && Objects.equals(vehicleId, move.vehicleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, distance);
    }

    @Override
    public String toString() {
        return vehicleId + " " + distance;
    }
}