package model.parking;

import model.vehicle.*;

/** @author Ikram Achir 22311184 */
public abstract class ParkingSpot {
    private String spotId;
    private boolean available = true;

    public ParkingSpot(String spotId) throws InvalidParkingSpotException {
        setSpotId(spotId);
    }

    public final void setSpotId(String spotId) throws InvalidParkingSpotException {
        if (spotId == null || spotId.trim().isEmpty() || spotId.contains(",")) {
            throw new InvalidParkingSpotException("Invalid spot ID");
        }
        this.spotId = spotId.trim();
    }

    public String getSpotId() { return spotId; }

    public boolean isAvailable() { return available; }

    public void occupy() throws InvalidParkingSpotException {
        if (!available) {
            throw new InvalidParkingSpotException("Spot already occupied");
        }
        available = false;
    }

    public void release() { available = true; }

    public abstract double getRateMultiplier();

    public abstract boolean canFit(Vehicle vehicle);
}
