package model.ticket;

import java.time.Duration;
import java.time.LocalDateTime;
import model.vehicle.Vehicle;
import model.parking.ParkingSpot;

/**
 * Abstarct parent class for all parking tickets
 * 
 * @author Haitam Bouzid 22312046
 */

public abstract class ParkingTicket{
    private String ticketId;
    private Vehicle vehicle;
    private ParkingSpot parkingSpot;
    private LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private boolean paid;

public ParkingTicket(  String ticketId, Vehicle vehicle,ParkingSpot parkingSpot,
                        LocalDateTime entryTime  )throws TicketException{

    setTicketId(ticketId);  
    setVehicle(vehicle);
    setParkingSpot(parkingSpot);
    setEntryTime(entryTime);

    this.exitTime = null ;
    this.paid = false ;
}

public abstract double calculateFee() throws TicketException;

public abstract String getTicketType();

public void closeTicket(LocalDateTime exitTime) throws TicketException {

    if (isClosed()) {
        throw new TicketException("Ticket is already closed.");
    }

    if(exitTime == null){
        throw new TicketException("Exit time cannot be null.");
    }

    if(!exitTime.isAfter(entryTime)){
        throw new TicketException("Exit time must be after entry time.");
    }

    this.exitTime = exitTime;
}

public boolean isClosed(){
    return exitTime != null;
}

public boolean isPaid(){
    return paid;
}

public void markAsPaid() throws TicketException {

    if (!isClosed()){
        throw new TicketException("Cannot pay for an open Ticket.");
    }

    if(paid){
        throw new TicketException("Ticket has been already paid.");
    }
    
    paid = true;
}

protected long getParckedSeconds() throws TicketException{

    if(!isClosed()){
        throw new TicketException("Cannot calculate fee before closing the ticket.");
    }

    long seconds = Duration.between(entryTime, exitTime).getSeconds();
    
    return Math.max(seconds,1);
}

protected double roundToTwoDecimals(double amount){
    return Math.round(amount*100.0)/ 100.0;
}

public String getTicketId(){
    return ticketId;
}

public Vehicle getVehicle(){
    return vehicle;
}

public ParkingSpot getParkingSpot(){
    return parkingSpot;
}

public LocalDateTime getEntryTime(){
    return entryTime;
}

public LocalDateTime getExitTime(){
    return exitTime;
}

public void setTicketId(String ticketId) throws TicketException {

    if(ticketId == null || ticketId.trim().isEmpty()){
        throw new TicketException("Ticket ID cannot be empty.");
    }
    this.ticketId= ticketId.trim();
}

public void setVehicle(Vehicle vehicle) throws TicketException {
    if(isClosed()){
        throw new TicketException("Cannot change vehicle after ticket closure.");
    }

    if (vehicle == null){
        throw new TicketException("Vehicle cannot be null.");
    }

    this.vehicle = vehicle ;
}

public void setParkingSpot(ParkingSpot parkingSpot) throws TicketException {
    if (isClosed()){
        throw new TicketException("cannot change parking spot after ticket closure.");
    }

    if(parkingSpot == null){
        throw new TicketException("Parking spot cannot be null.");
    }

    this.parkingSpot = parkingSpot;
}

public void setEntryTime(LocalDateTime entryTime) throws TicketException {
    if(isClosed()){
        throw new TicketException("Cannot change entry time ticket closure.");
    }

    if(entryTime == null){
        throw new TicketException("Entry time cannot be null.");
    }

    this.entryTime = entryTime ;
}

@Override
public String toString(){
    return "Ticket ID: "+ ticketId + ", Vehicle: " + vehicle.getPlateNumber()
            + ", Parking Spot: "+ parkingSpot.getSpotId() + ", Type: "+ getTicketType()
            + ", Status: " + (isClosed() ? "Closed" : "Open") + ", Paid: "+ paid;
}
                        
}