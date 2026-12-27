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
    private final String ticketId;
    private final Vehicle vehicle;
    private final ParkingSpot parkingSpot;
    private final LocalDateTime entryTime;
    private LocalDateTime exitTime;
    private boolean paid;

public ParkingTicket(  String ticketId, Vehicle vehicle,ParkingSpot parkingSpot,
                        LocalDateTime entryTime  )throws TicketException{

    if (ticketId == null || ticketId.trim().isEmpty()) {
    throw new TicketException("Ticket ID cannot be empty.");
    }
   this.ticketId = ticketId.trim();

    if (vehicle == null) {
    throw new TicketException("Vehicle cannot be null.");
    }
    this.vehicle = vehicle;

    if (parkingSpot == null) {
    throw new TicketException("Parking spot cannot be null.");
    }
    this.parkingSpot = parkingSpot;

   if (entryTime == null) {
    throw new TicketException("Entry time cannot be null.");
    }
    this.entryTime = entryTime;

    this.exitTime = null;
    this.paid = false;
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

protected long getParkedSeconds() throws TicketException{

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

@Override
public String toString(){
    return "Ticket ID: "+ ticketId + ", Vehicle: " + vehicle.getPlateNumber()
            + ", Parking Spot: "+ parkingSpot.getSpotId() + ", Type: "+ getTicketType()
            + ", Status: " + (isClosed() ? "Closed" : "Open") + ", Paid: "+ paid;
}
                        
}