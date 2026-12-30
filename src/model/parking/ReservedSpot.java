package model.parking;

import model.vehicle.*;

/** @author Ikram Achir 22311184*/
public class ReservedSpot extends ParkingSpot {
     private String reservationName;
    private String reservedPlateNumber;

    public ReservedSpot(String spotId, String reservationName, String reservedPlateNumber) throws ParkingSpotException {
        super(spotId);
        setReservationName(reservationName);
        setReservedPlateNumber(reservedPlateNumber);
    }

    public void setReservationName(String reservationName) throws ParkingSpotException {
    if (reservationName == null || reservationName.trim().isEmpty()) {
        throw new ParkingSpotException("Invalid reservation name");
    }
    this.reservationName = reservationName.trim();
    }

    public void setReservedPlateNumber(String reservedPlateNumber) throws ParkingSpotException {
    if (reservedPlateNumber == null || reservedPlateNumber.trim().isEmpty()) {
        throw new ParkingSpotException("Invalid reserved plate number");
    }
    this.reservedPlateNumber = reservedPlateNumber.trim().toUpperCase().replaceAll("\\s+", "");
    }

    public String getReservationName() {
    return reservationName;
    }

    public String getReservedPlateNumber() {
    return reservedPlateNumber;
    }
    

    @Override
    public double getRateMultiplier() { return 1.5; }

    @Override
public boolean canAccommodate(Vehicle vehicle) {
    return vehicle != null
            && vehicle.getPlateNumber().equalsIgnoreCase(reservedPlateNumber);
    }
}
