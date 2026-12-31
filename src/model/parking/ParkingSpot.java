package model.parking;
import model.Describable;

import model.vehicle.*;

/** @author Ikram Achir 22311184 */
public abstract class ParkingSpot implements Describable {
    
    private String spotId;
    private boolean occupied = false;

    public ParkingSpot(String spotId) throws ParkingSpotException {
        setSpotId(spotId);
    }

    public final void setSpotId(String spotId) throws ParkingSpotException {
        if (spotId == null || spotId.trim().isEmpty() || spotId.contains(",")) {
            throw new ParkingSpotException("Invalid spot ID");
        }
        this.spotId = spotId.trim();
    }

    public String getSpotId() { return spotId; }

    public boolean isOccupied() { return occupied; }

    @Override
    public String getDescription() {
    return "Spot ID: " + spotId
            + " | Occupied: " + occupied;
    }

    public void occupy(Vehicle vehicle) throws ParkingSpotException {
    if (occupied) {
        throw new ParkingSpotException("Spot already occupied");
    }

    if (!canAccommodate(vehicle)) {
        throw new ParkingSpotException("Vehicle cannot use this parking spot");
    }

    occupied = true;
    }

    public void release() { occupied = false; }

    public abstract double getRateMultiplier();

    public abstract boolean canAccommodate(Vehicle vehicle);
    @Override
    public String toString() {
    return getDescription();
    }
}
