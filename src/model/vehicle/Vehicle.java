package model.vehicle;

import java.util.Locale;
import model.Describable;


  @author Laith Fararjeh
 
public abstract class Vehicle implements Describable {
    private static final double BASE_HOURLY_RATE = 10.0;

    private String vehicleId;
    private String plateNumber;
    private String brand;

    public Vehicle(String vehicleId, String plateNumber, String brand) throws VehicleException {
        setVehicleId(vehicleId);
        setPlateNumber(plateNumber);
        this.brand = validateBrand(brand);
    }

    public String getVehicleId() {
        return vehicleId;
    }

    public String getPlateNumber() {
        return plateNumber;
    }

    public String getBrand() {
        return brand;
    }

    /* Identity fields are set only during construction. This protects DataStore keys. */
    private void setVehicleId(String vehicleId) throws VehicleException {
        if (vehicleId == null || vehicleId.trim().isEmpty()) {
            throw new VehicleException("Vehicle ID cannot be empty.");
        }
        String value = vehicleId.trim();
        checkNoComma(value);
        this.vehicleId = value;
    }

    private void setPlateNumber(String plateNumber) throws VehicleException {
        if (plateNumber == null || plateNumber.trim().isEmpty()) {
            throw new VehicleException("Plate number cannot be empty.");
        }
        String value = plateNumber.trim().toUpperCase(Locale.ROOT);
        if (containsWhitespace(value)) {
            throw new VehicleException("Plate number cannot contain spaces.");
        }
        checkNoComma(value);
        this.plateNumber = value;
    }

    public void setBrand(String brand) throws VehicleException {
        this.brand = validateBrand(brand);
    }

    private String validateBrand(String brand) throws VehicleException {
        if (brand == null || brand.trim().isEmpty()) {
            throw new VehicleException("Brand cannot be empty.");
        }
        String value = brand.trim();
        checkNoComma(value);
        return value;
    }

    private boolean containsWhitespace(String value) {
        for (int i = 0; i < value.length(); i++) {
            if (Character.isWhitespace(value.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    private void checkNoComma(String value) throws VehicleException {
        if (value.contains(",")) {
            throw new VehicleException("Commas are not allowed in vehicle data.");
        }
    }

    protected double getBaseHourlyRate() {
        return BASE_HOURLY_RATE;
    }

    public abstract double getHourlyRate();

    @Override
    public String getDescription() {
        return "ID: " + vehicleId + " | Plate: " + plateNumber + " | Brand: " + brand;
    }

    @Override
    public String toString() {
        return getDescription();
    }
}
