package model.parking;

import model.vehicle.*;

/** @author Ikram Achir 22311184 */
public class CarSpot extends ParkingSpot {
    public CarSpot(String spotId) throws InvalidParkingSpotException {
        super(spotId);
    }

    @Override
    public double getRateMultiplier() { return 1.0; }

    @Override
    public boolean canFit(Vehicle vehicle) { return vehicle instanceof Car; }
}
