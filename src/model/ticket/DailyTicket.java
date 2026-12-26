package model.ticket;

import java.time.LocalDateTime;
import model.vehicle.Vehicle;
import model.parking.ParkingSpot;

/**
 * Represents a parking ticket charged by the day
 * @author Haitam Bouzid 22312046
 */

public class DailyTicket extends ParkingTicket{
    
    private static final long SECONDS_PER_DAY = 86400;
    private static final double DAILY_RATE_HOURS = 8.0;

    public DailyTicket(String ticketId,Vehicle vehicle,ParkingSpot parkingSpot,LocalDateTime entryTime) throws TicketException{
        super(ticketId, vehicle, parkingSpot, entryTime);
    }

    @Override
    public double calculateFee() throws TicketException{
        
        long totalSeconds = getParkedSeconds();
        long chargedDays = (totalSeconds + SECONDS_PER_DAY -1) / SECONDS_PER_DAY ;
        double dailyRate = DAILY_RATE_HOURS * getVehicle().getHourlyRate();
        double fee = chargedDays * dailyRate * getParkingSpot().getRateMultiplier();

        return roundToTwoDecimals(fee);
    }

    @Override 
    public String getTicketType(){
        return "Daily";
    }
}