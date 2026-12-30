package controller;

import java.time.LocalDateTime;
import java.util.ArrayList; 
import datastore.DataStore;
import model.parking.ParkingSpot;
import model.parking.ParkingSpotException;
import model.ticket.DailyTicket;
import model.ticket.HourlyTicket;
import model.ticket.ParkingTicket;
import model.ticket.TicketException;
import model.vehicle.Vehicle;
import model.vehicle.VehicleException;
import observer.DataObserver;

/**
 * @author Haitam Bouzid 22312046
 */

public class TicketController {
    private final DataStore dataStore;

    public TicketController(){
    dataStore = DataStore.getInstance();
    }
    public ArrayList<Vehicle> getVehicles() {
    return dataStore.getVehicles();
    }

    public ArrayList<ParkingSpot> getParkingSpots() {
    return dataStore.getParkingSpots();
    }
    public void addTicket(String type,String ticketId,String vehicleId,String spotId) throws TicketException, VehicleException ,ParkingSpotException{
    
    Vehicle vehicle = dataStore.getVehicle(vehicleId);

    if ( vehicle == null){
        throw new VehicleException("Vehicle not found.");
    }

    ParkingSpot spot = dataStore.getParkingSpot(spotId);

    if(spot == null){
        throw new ParkingSpotException("Parking spot not found.");
    }

    ParkingTicket ticket;

    if("Hourly".equals(type)){
        ticket = new HourlyTicket(ticketId, vehicle , spot,LocalDateTime.now());
    }else if ("Daily".equals(type)){
        ticket = new DailyTicket(ticketId, vehicle, spot ,LocalDateTime.now());
    }
    else {
        throw new TicketException("Select a valid ticket type.");
    }

    spot.occupy(vehicle);

    try{
        dataStore.addTicket(ticket);
    } catch ( TicketException ex){
        spot.release();
        throw ex;
    }
    }

    public void closeTicket(String ticketId) throws TicketException {
    
    ParkingTicket ticket = dataStore.getTicket(ticketId);

    if (ticket == null){
        throw new TicketException("Ticket not found.");
    }
    ticket.closeTicket(LocalDateTime.now());
    ticket.getParkingSpot().release();

    dataStore.notifyObservers("tickets");
    dataStore.notifyObservers("spots");
    }

    public void deleteTicket (String ticketId) throws TicketException {
    dataStore.deleteTicket(ticketId);
    }

    public ArrayList <ParkingTicket> getTickets(){
    return dataStore.getTickets();
    }   

    public double getExpectedRevenue() throws TicketException{
    return dataStore.getExpectedRevenue();
    }

    public void addObserver(DataObserver observer){
    dataStore.addObserver(observer);
    }   
}