package model.ticket;

import java.time.LocalDateTime;
import model.vehicle.Vehicle;
import model.parking.ParkingSpot;

/**
 * Represents a parking ticket charged by the hour
 * 
 * @author Haitam Bouzid 22312046
 */

public class HourlyTicket extends ParkingTicket {
    private static final long SECONDS_PER_HOUR = 3600;

    public HourlyTicket(String ticketId,Vehicle vehicle,ParkingSpot parkingSpot,LocalDateTime entryTime)
                         throws TicketException {
        super(ticketId,vehicle,parkingSpot,entryTime);
    }
    @Override
    public double calculateFee() throws TicketException{
        long totalSeconds = getParkedSeconds();
        long chargedHours = (totalSeconds + SECONDS_PER_HOUR - 1) / SECONDS_PER_HOUR;
        double fee = chargedHours * getVehicle().getHourlyRate() * getParkingSpot().getRateMultiplier();

        return roundToTwoDecimals(fee);
    }

    @Override 
    public String getTicketType(){
        return "Hourly";
    }
                    
}