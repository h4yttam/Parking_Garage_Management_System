package model.vehicle;

/** 
*@author Laith Fararjeh
*/

public class Motorcycle extends Vehicle {
    private static final int MAX_CAPACITY = 2500;
    private static final int SMALL_ENGINE_LIMIT = 250;
    private static final double SMALL_ENGINE_FACTOR = 0.5;
    private static final double LARGE_ENGINE_FACTOR = 0.75;

    private int engineCapacity;

    public Motorcycle(String vehicleId, String plateNumber, String brand, int engineCapacity)
            throws VehicleException {
        super(vehicleId, plateNumber, brand);
        this.engineCapacity = validateEngineCapacity(engineCapacity);
    }

    public int getEngineCapacity() {
        return engineCapacity;
    }

    public void setEngineCapacity(int engineCapacity) throws VehicleException {
        this.engineCapacity = validateEngineCapacity(engineCapacity);
    }

    private int validateEngineCapacity(int engineCapacity) throws VehicleException {
        if (engineCapacity <= 0 || engineCapacity > MAX_CAPACITY) {
            throw new VehicleException("Engine capacity must be between 1 and "
                    + MAX_CAPACITY + " cc.");
        }
        return engineCapacity;
    }

    @Override
    public double getHourlyRate() {
        if (engineCapacity <= SMALL_ENGINE_LIMIT) {
            return getBaseHourlyRate() * SMALL_ENGINE_FACTOR;
        }
        return getBaseHourlyRate() * LARGE_ENGINE_FACTOR;
    }

    @Override
    public String getDescription() {
        return "Motorcycle | " + super.getDescription() + " | Engine: " + engineCapacity
                + " cc | Rate: " + getHourlyRate();
    }
}
