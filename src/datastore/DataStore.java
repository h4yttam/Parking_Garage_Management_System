package datastore;

import java.util.ArrayList;
import java.util.HashMap;

import model.parking.ParkingSpot;
import model.parking.ParkingSpotException;
import model.payment.Payment;
import model.payment.PaymentException;
import model.ticket.ParkingTicket;
import model.ticket.TicketException;
import model.vehicle.Vehicle;
import model.vehicle.VehicleException;
import observer.DataObserver;
import observer.Subject;

/** 
*@author Laith Fararjeh
*/

public class DataStore implements Subject {
    private static DataStore instance;

    private final ArrayList<Vehicle> vehicles = new ArrayList<>();
    private final ArrayList<ParkingSpot> spots = new ArrayList<>();
    private final ArrayList<ParkingTicket> tickets = new ArrayList<>();
    private final ArrayList<Payment> payments = new ArrayList<>();

    private final HashMap<String, Vehicle> vehicleMap = new HashMap<>();
    private final HashMap<String, ParkingSpot> spotMap = new HashMap<>();
    private final HashMap<String, ParkingTicket> ticketMap = new HashMap<>();
    private final HashMap<String, Payment> paymentMap = new HashMap<>();

    private final ArrayList<DataObserver> observers = new ArrayList<>();

    private DataStore() {
    }

    public static DataStore getInstance() {
        if (instance == null) {
            instance = new DataStore();
        }
        return instance;
    }

   
    @Override
    public void addObserver(DataObserver observer) {
        if (observer != null && !observers.contains(observer)) {
            observers.add(observer);
        }
    }

    @Override
    public void removeObserver(DataObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers(String dataType) {
        ArrayList<DataObserver> currentObservers = new ArrayList<>(observers);
        for (DataObserver observer : currentObservers) {
            observer.onDataChanged(dataType);
        }
    }

    // ---------- Vehicles ----------
    public void addVehicle(Vehicle vehicle) throws VehicleException {
        if (vehicle == null) {
            throw new VehicleException("No vehicle was given.");
        }
        if (vehicleIdExists(vehicle.getVehicleId())) {
            throw new VehicleException("Vehicle ID already exists.");
        }
        if (plateNumberExists(vehicle.getPlateNumber())) {
            throw new VehicleException("Plate number already exists.");
        }
        vehicles.add(vehicle);
        vehicleMap.put(vehicle.getVehicleId(), vehicle);
        notifyObservers("vehicles");
    }

    public Vehicle getVehicle(String vehicleId) {
        if (vehicleId == null) {
            return null;
        }
        return vehicleMap.get(vehicleId.trim());
    }

    public Vehicle getVehicleByPlate(String plateNumber) {
        if (plateNumber == null) {
            return null;
        }
        String searchedPlate = plateNumber.trim();
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getPlateNumber().equalsIgnoreCase(searchedPlate)) {
                return vehicle;
            }
        }
        return null;
    }

    public boolean vehicleIdExists(String vehicleId) {
        return getVehicle(vehicleId) != null;
    }

    public boolean plateNumberExists(String plateNumber) {
        return getVehicleByPlate(plateNumber) != null;
    }

    public void deleteVehicle(String vehicleId) throws VehicleException {
        Vehicle vehicle = getVehicle(vehicleId);
        if (vehicle == null) {
            throw new VehicleException("Vehicle not found.");
        }
        for (ParkingTicket ticket : tickets) {
            if (ticket.getVehicle() == vehicle) {
                throw new VehicleException("This vehicle has a ticket. Delete the ticket first.");
            }
        }
        vehicles.remove(vehicle);
        vehicleMap.remove(vehicle.getVehicleId());
        notifyObservers("vehicles");
    }

    public ArrayList<Vehicle> getVehicles() {
        return new ArrayList<>(vehicles);
    }

    
    public void addParkingSpot(ParkingSpot spot) throws ParkingSpotException {
        if (spot == null) {
            throw new ParkingSpotException("No parking spot was given.");
        }
        if (spot.getSpotId() == null || spot.getSpotId().trim().isEmpty()) {
            throw new ParkingSpotException("Parking spot ID cannot be empty.");
        }
        if (spotMap.containsKey(spot.getSpotId().trim())) {
            throw new ParkingSpotException("Spot ID already exists.");
        }
        spots.add(spot);
        spotMap.put(spot.getSpotId().trim(), spot);
        notifyObservers("spots");
    }

    public ParkingSpot getParkingSpot(String spotId) {
        if (spotId == null) {
            return null;
        }
        return spotMap.get(spotId.trim());
    }

    public void deleteParkingSpot(String spotId) throws ParkingSpotException {
        ParkingSpot spot = getParkingSpot(spotId);
        if (spot == null) {
            throw new ParkingSpotException("Parking spot not found.");
        }
        if (spot.isOccupied()) {
            throw new ParkingSpotException("An occupied spot cannot be deleted.");
        }
        for (ParkingTicket ticket : tickets) {
            if (ticket.getParkingSpot() == spot) {
                throw new ParkingSpotException("This spot has a ticket. Delete the ticket first.");
            }
        }
        spots.remove(spot);
        spotMap.remove(spotId.trim());
        notifyObservers("spots");
    }

    public ArrayList<ParkingSpot> getParkingSpots() {
        return new ArrayList<>(spots);
    }

    
    public void addTicket(ParkingTicket ticket) throws TicketException {
        if (ticket == null) {
            throw new TicketException("No ticket was given.");
        }
        if (ticket.getTicketId() == null || ticket.getTicketId().trim().isEmpty()) {
            throw new TicketException("Ticket ID cannot be empty.");
        }
        if (ticketMap.containsKey(ticket.getTicketId().trim())) {
            throw new TicketException("Ticket ID already exists.");
        }

        Vehicle vehicle = ticket.getVehicle();
        if (vehicle == null || getVehicle(vehicle.getVehicleId()) != vehicle) {
            throw new TicketException("The ticket's vehicle is not registered.");
        }

        ParkingSpot spot = ticket.getParkingSpot();
        if (spot == null || getParkingSpot(spot.getSpotId()) != spot) {
            throw new TicketException("The ticket's parking spot is not registered.");
        }

        if (!ticket.isClosed()) {
            if (!spot.isOccupied()) {
                throw new TicketException("Occupy the parking spot before adding an open ticket.");
            }
            for (ParkingTicket other : tickets) {
                if (!other.isClosed()
                        && (other.getVehicle() == vehicle || other.getParkingSpot() == spot)) {
                    throw new TicketException("This vehicle or parking spot already has an open ticket.");
                }
            }
        }

        tickets.add(ticket);
        ticketMap.put(ticket.getTicketId().trim(), ticket);
        notifyObservers("tickets");
    }

    public ParkingTicket getTicket(String ticketId) {
        if (ticketId == null) {
            return null;
        }
        return ticketMap.get(ticketId.trim());
    }

    public void deleteTicket(String ticketId) throws TicketException {
        ParkingTicket ticket = getTicket(ticketId);
        if (ticket == null) {
            throw new TicketException("Ticket not found.");
        }
        if (!ticket.isClosed()) {
            throw new TicketException("Close the ticket before deleting it.");
        }
        for (Payment payment : payments) {
            if (payment.getTicket() == ticket) {
                throw new TicketException("A ticket with a completed payment cannot be deleted.");
            }
        }
        tickets.remove(ticket);
        ticketMap.remove(ticket.getTicketId().trim());
        notifyObservers("tickets");
    }

    public ArrayList<ParkingTicket> getTickets() {
        return new ArrayList<>(tickets);
    }

    
    public double getExpectedRevenue() throws TicketException {
        double total = 0.0;
        for (ParkingTicket ticket : tickets) {
            if (ticket.isClosed() && !ticket.isPaid()) {
                total += ticket.calculateFee();
            }
        }
        return total;
    }

    
    public void processAndAddPayment(Payment payment)
        throws PaymentException {

    checkNewPayment(payment);

    payment.processPayment();

    if (!payment.getTicket().isPaid()) {
        throw new PaymentException(
                "Payment was not completed: the ticket is still unpaid.");
    }

    storePayment(payment);

    notifyObservers("payments");
    notifyObservers("tickets");
    }

    
    public void addPayment(Payment payment) throws PaymentException {

    checkPaymentRecord(payment);

    if (!payment.getTicket().isPaid()) {
        throw new PaymentException("A loaded payment must reference a paid ticket.");
    }

    if (!"Completed".equals(payment.getPaymentStatus())) {
        throw new PaymentException("Only completed payments can be loaded.");
    }

    double expectedTicketFee;

    try {
        expectedTicketFee = payment.getTicket().calculateFee();
    } catch (TicketException ex) {
        throw new PaymentException(ex.getMessage());
    }

    if (Math.abs(payment.getTicketFee() - expectedTicketFee) > 0.001) {
        throw new PaymentException("Stored ticket fee does not match the ticket fee.");
    }

    double expectedProcessingFee = Math.round(payment.calculateProcessingFee() * 100.0) / 100.0;

    if (Math.abs(payment.getProcessingFee() - expectedProcessingFee) > 0.001) {
        throw new PaymentException("Invalid payment processing fee.");
    }

    double expectedTotalAmount = Math.round((expectedTicketFee + expectedProcessingFee) * 100.0) / 100.0;

    if (Math.abs(payment.getTotalAmount() - expectedTotalAmount) > 0.001) {
        throw new PaymentException("Invalid payment total amount.");
    }

    storePayment(payment);
    notifyObservers("payments");
    }

    private void checkNewPayment(Payment payment) throws PaymentException {
        checkPaymentRecord(payment);
        ParkingTicket ticket = payment.getTicket();
        if (!ticket.isClosed()) {
            throw new PaymentException("Close the ticket before paying it.");
        }
        if (ticket.isPaid()) {
            throw new PaymentException("This ticket is already paid.");
        }
    }

    private void checkPaymentRecord(Payment payment) throws PaymentException {
        if (payment == null) {
            throw new PaymentException("No payment was given.");
        }
        if (payment.getPaymentId() == null || payment.getPaymentId().trim().isEmpty()) {
            throw new PaymentException("Payment ID cannot be empty.");
        }
        if (paymentMap.containsKey(payment.getPaymentId().trim())) {
            throw new PaymentException("Payment ID already exists.");
        }
        ParkingTicket ticket = payment.getTicket();
        if (ticket == null || getTicket(ticket.getTicketId()) != ticket) {
            throw new PaymentException("The payment's ticket is not registered.");
        }
        if (!ticket.isClosed()) {
            throw new PaymentException("A payment must reference a closed ticket.");
        }
        for (Payment other : payments) {
            if (other.getTicket() == ticket) {
                throw new PaymentException("This ticket already has a payment.");
            }
        }
    }

    private void storePayment(Payment payment) {
        payments.add(payment);
        paymentMap.put(payment.getPaymentId().trim(), payment);
    }

    public Payment getPayment(String paymentId) {
        if (paymentId == null) {
            return null;
        }
        return paymentMap.get(paymentId.trim());
    }

    
   public void deletePayment(String paymentId) throws PaymentException {
    Payment payment = getPayment(paymentId);

    if (payment == null) {
        throw new PaymentException("Payment not found.");
    }

    throw new PaymentException("Completed payments cannot be deleted.");
    }
    public ArrayList<Payment> getPayments() {
        return new ArrayList<>(payments);
    }
}
