package model.parking;

import model.vehicle.*;

/** @author Ikram Achir 22311184 */
public class RegularSpot extends ParkingSpot {
    public RegularSpot(String spotId) throws ParkingSpotException {
        super(spotId);
    }

    @Override
    public double getRateMultiplier() { return 1.0; }

    @Override
    public boolean canAccommodate(Vehicle vehicle) {
    return vehicle != null;
    }
}
