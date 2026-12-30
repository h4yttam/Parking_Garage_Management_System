package controller;

import java.util.ArrayList;

import datastore.DataStore;
import model.parking.ParkingSpot;
import model.parking.ParkingSpotException;
import model.parking.RegularSpot;
import model.parking.ReservedSpot;
import observer.DataObserver;

/**
 * @author Ikram Achir 22311184
 */

public class ParkingSpotController {

    private DataStore dataStore;

    public ParkingSpotController() {
        dataStore = DataStore.getInstance();
    }

    public void addParkingSpot(String type, String spotId,
            String reservationName, String reservedPlateNumber)
            throws ParkingSpotException {

        ParkingSpot spot;

        if ("Regular".equals(type)) {
            spot = new RegularSpot(spotId);

        } else if ("Reserved".equals(type)) {
            spot = new ReservedSpot(spotId, reservationName, reservedPlateNumber);

        } else {
            throw new ParkingSpotException("Select a valid parking spot type.");
        }

        dataStore.addParkingSpot(spot);
    }

    public void deleteParkingSpot(String spotId) throws ParkingSpotException {
        dataStore.deleteParkingSpot(spotId);
    }

    public void addObserver(DataObserver observer) {
        dataStore.addObserver(observer);
    }

    public ArrayList<ParkingSpot> getParkingSpots() {
        return dataStore.getParkingSpots();
    }
}