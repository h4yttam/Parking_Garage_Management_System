package model.parking;

import model.vehicle.*;

/** @author Ikram Achir 22311184*/
public class MotorcycleSpot extends ParkingSpot {
    public MotorcycleSpot(String spotId) throws InvalidParkingSpotException {
        super(spotId);
    }

    @Override
    public double getRateMultiplier() { return 0.5; }

    @Override
    public boolean canFit(Vehicle vehicle) { return vehicle instanceof Motorcycle; }
}
