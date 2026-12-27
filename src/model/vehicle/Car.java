package model.vehicle;

/** 
*@author Laith Fararjeh
*/

public class Car extends Vehicle {
    private static final int MIN_DOORS = 2;
    private static final int MAX_DOORS = 5;
    private static final double SURCHARGE_PER_DOOR = 1.5;

    private int numberOfDoors;

    public Car(String vehicleId, String plateNumber, String brand, int numberOfDoors)
            throws VehicleException {
        super(vehicleId, plateNumber, brand);
        this.numberOfDoors = validateNumberOfDoors(numberOfDoors);
    }

    public int getNumberOfDoors() {
        return numberOfDoors;
    }

    public void setNumberOfDoors(int numberOfDoors) throws VehicleException {
        this.numberOfDoors = validateNumberOfDoors(numberOfDoors);
    }

    private int validateNumberOfDoors(int numberOfDoors) throws VehicleException {
        if (numberOfDoors < MIN_DOORS || numberOfDoors > MAX_DOORS) {
            throw new VehicleException("Number of doors must be between "
                    + MIN_DOORS + " and " + MAX_DOORS + ".");
        }
        return numberOfDoors;
    }

    @Override
    public double getHourlyRate() {
        int extraDoors = numberOfDoors - MIN_DOORS;
        return getBaseHourlyRate() + extraDoors * SURCHARGE_PER_DOOR;
    }

    @Override
    public String getDescription() {
        return "Car | " + super.getDescription() + " | Doors: " + numberOfDoors
                + " | Rate: " + getHourlyRate();
    }
}
