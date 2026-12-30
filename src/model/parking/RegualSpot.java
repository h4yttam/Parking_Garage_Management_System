package model.parking;

import model.vehicle.*;

/** @author Ikram Achir 22311184 */
public class RegualSpot extends ParkingSpot {
    public RegualSpot(String spotId) throws ParkingSpotException {
        super(spotId);
    }

    @Override
    public double getRateMultiplier() { return 1.0; }

    @Override
    public boolean canAccommodate(Vehicle vehicle) { return vehicle instanceof Car; }
}
