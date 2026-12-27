package controller;

import java.util.ArrayList;

import datastore.DataStore;
import model.vehicle.Car;
import model.vehicle.Motorcycle;
import model.vehicle.Vehicle;
import model.vehicle.VehicleException;
import observer.DataObserver;

/** 
*@author Laith Fararjeh
*/

public class VehicleController {
    private DataStore dataStore;

    public VehicleController() {
        dataStore = DataStore.getInstance();
    }

    public void addVehicle(String type, String vehicleId, String plateNumber,
            String brand, int extraValue) throws VehicleException {
        Vehicle vehicle;
        if ("Car".equals(type)) {
            vehicle = new Car(vehicleId, plateNumber, brand, extraValue);
        } else if ("Motorcycle".equals(type)) {
            vehicle = new Motorcycle(vehicleId, plateNumber, brand, extraValue);
        } else {
            throw new VehicleException("Select a valid vehicle type.");
        }
        dataStore.addVehicle(vehicle);
    }

    public void deleteVehicle(String vehicleId) throws VehicleException {
        dataStore.deleteVehicle(vehicleId);
    }

    public void addObserver(DataObserver observer) {
        dataStore.addObserver(observer);
    }

    public ArrayList<Vehicle> getVehicles() {
        return dataStore.getVehicles();
    }
}
