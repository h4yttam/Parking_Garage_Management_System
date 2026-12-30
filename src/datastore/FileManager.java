package datastore;

/**
 * @author Haitam Bouzid 22312046
 */

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.ArrayList;

import model.vehicle.Vehicle;
import model.vehicle.Car;
import model.vehicle.Motorcycle;
import model.vehicle.VehicleException;

import model.parking.ParkingSpot;
import model.parking.RegularSpot;
import model.parking.ReservedSpot;
import model.parking.ParkingSpotException;

import model.ticket.ParkingTicket;
import model.ticket.HourlyTicket;
import model.ticket.DailyTicket;
import model.ticket.TicketException;

public class FileManager {

    private static final String DATA_FOLDER = "data";

    private static final String VEHICLES_FILE = DATA_FOLDER + "/vehicles.csv";
    private static final String SPOTS_FILE = DATA_FOLDER + "/parking_spots.csv";
    private static final String TICKETS_FILE = DATA_FOLDER + "/tickets.csv";

    private final DataStore dataStore;

    public FileManager() {
        dataStore = DataStore.getInstance();
    }

    public void saveAll() throws IOException {
        Files.createDirectories(Paths.get(DATA_FOLDER));

        saveVehicles();
        saveParkingSpots();
        saveTickets();
    }


    public void loadAll() throws IOException {
        Files.createDirectories(Paths.get(DATA_FOLDER));

        loadVehicles();
        loadParkingSpots();
        loadTickets();
    }

    public void saveVehicles() throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(VEHICLES_FILE), StandardCharsets.UTF_8)) {

            for (Vehicle vehicle : dataStore.getVehicles()) {

                String type;
                int extraValue;

                if (vehicle instanceof Car) {
                    type = "Car";
                    extraValue = ((Car) vehicle).getNumberOfDoors();

                } else if (vehicle instanceof Motorcycle) {
                    type = "Motorcycle";
                    extraValue = ((Motorcycle) vehicle).getEngineCapacity();

                } else {
                    continue;
                }

                writeRow(writer,
                        type,
                        vehicle.getVehicleId(),
                        vehicle.getPlateNumber(),
                        vehicle.getBrand(),
                        String.valueOf(extraValue));
            }
        }
    }

    public void loadVehicles() throws IOException {

        Path file = Paths.get(VEHICLES_FILE);

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    ArrayList<String> values = parseRow(line);

                    if (values.size() != 5) {
                        throw new IllegalArgumentException("Invalid vehicle record.");
                    }

                    String type = values.get(0);
                    String id = values.get(1);
                    String plate = values.get(2);
                    String brand = values.get(3);
                    int extraValue = Integer.parseInt(values.get(4));

                    Vehicle vehicle;

                    if ("Car".equals(type)) {
                        vehicle = new Car(id, plate, brand, extraValue);

                    } else if ("Motorcycle".equals(type)) {
                        vehicle = new Motorcycle(id, plate, brand, extraValue);

                    } else {
                        throw new IllegalArgumentException("Unknown vehicle type.");
                    }

                    dataStore.addVehicle(vehicle);

                } catch (Exception ex) {
                    System.err.println("Could not load vehicle: " + ex.getMessage());
                }
            }
        }
    }

    public void saveParkingSpots() throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(SPOTS_FILE), StandardCharsets.UTF_8)) {

            for (ParkingSpot spot : dataStore.getParkingSpots()) {

                if (spot instanceof ReservedSpot) {

                    ReservedSpot reserved = (ReservedSpot) spot;

                    writeRow(writer,
                            "Reserved",
                            spot.getSpotId(),
                            reserved.getReservationName(),
                            reserved.getReservedPlateNumber());

                } else if (spot instanceof RegularSpot) {

                    writeRow(writer,
                            "Regular",
                            spot.getSpotId(),
                            "",
                            "");
                }
            }
        }
    }

    public void loadParkingSpots() throws IOException {

        Path file = Paths.get(SPOTS_FILE);

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    ArrayList<String> values = parseRow(line);

                    if (values.size() != 4) {
                        throw new IllegalArgumentException("Invalid parking spot record.");
                    }

                    String type = values.get(0);
                    String id = values.get(1);

                    ParkingSpot spot;

                    if ("Regular".equals(type)) {
                        spot = new RegularSpot(id);

                    } else if ("Reserved".equals(type)) {
                        spot = new ReservedSpot(
                                id,
                                values.get(2),
                                values.get(3));

                    } else {
                        throw new IllegalArgumentException("Unknown parking spot type.");
                    }

                    dataStore.addParkingSpot(spot);

                } catch (Exception ex) {
                    System.err.println("Could not load parking spot: " + ex.getMessage());
                }
            }
        }
    }

    public void saveTickets() throws IOException {

        try (BufferedWriter writer = Files.newBufferedWriter(
                Paths.get(TICKETS_FILE), StandardCharsets.UTF_8)) {

            for (ParkingTicket ticket : dataStore.getTickets()) {

                String exitTime = "";

                if (ticket.isClosed()) {
                    exitTime = ticket.getExitTime().toString();
                }

                writeRow(writer,
                        ticket.getTicketType(),
                        ticket.getTicketId(),
                        ticket.getVehicle().getVehicleId(),
                        ticket.getParkingSpot().getSpotId(),
                        ticket.getEntryTime().toString(),
                        exitTime,
                        String.valueOf(ticket.isPaid()));
            }
        }
    }

    public void loadTickets() throws IOException {

        Path file = Paths.get(TICKETS_FILE);

        if (!Files.exists(file)) {
            return;
        }

        try (BufferedReader reader = Files.newBufferedReader(
                file, StandardCharsets.UTF_8)) {

            String line;

            while ((line = reader.readLine()) != null) {
                try {
                    ArrayList<String> values = parseRow(line);

                    if (values.size() != 7) {
                        throw new IllegalArgumentException("Invalid ticket record.");
                    }

                    String type = values.get(0);
                    String ticketId = values.get(1);
                    String vehicleId = values.get(2);
                    String spotId = values.get(3);

                    LocalDateTime entryTime =
                            LocalDateTime.parse(values.get(4));

                    String exitValue = values.get(5);
                    boolean paid = Boolean.parseBoolean(values.get(6));

                    Vehicle vehicle = dataStore.getVehicle(vehicleId);
                    ParkingSpot spot = dataStore.getParkingSpot(spotId);

                    if (vehicle == null || spot == null) {
                        throw new IllegalArgumentException(
                                "Ticket references a missing vehicle or parking spot.");
                    }

                    ParkingTicket ticket;

                    if ("Hourly".equals(type)) {
                        ticket = new HourlyTicket(
                                ticketId, vehicle, spot, entryTime);

                    } else if ("Daily".equals(type)) {
                        ticket = new DailyTicket(
                                ticketId, vehicle, spot, entryTime);

                    } else {
                        throw new IllegalArgumentException("Unknown ticket type.");
                    }

                    if (!exitValue.isEmpty()) {
                        LocalDateTime exitTime = LocalDateTime.parse(exitValue);
                        ticket.closeTicket(exitTime);
                    }

                    if (paid) {
                        ticket.markAsPaid();
                    }

                    if (!ticket.isClosed()) {
                        spot.occupy(vehicle);
                    }

                    dataStore.addTicket(ticket);

                } catch (Exception ex) {
                    System.err.println("Could not load ticket: " + ex.getMessage());
                }
            }
        }
    }

   
    private void writeRow(BufferedWriter writer, String... values)
            throws IOException {

        for (int i = 0; i < values.length; i++) {

            if (i > 0) {
                writer.write(",");
            }

            String value = values[i] == null ? "" : values[i];

            writer.write("\"");
            writer.write(value.replace("\"", "\"\""));
            writer.write("\"");
        }

        writer.newLine();
    }

    private ArrayList<String> parseRow(String line) {

        ArrayList<String> values = new ArrayList<>();
        StringBuilder current = new StringBuilder();

        boolean insideQuotes = false;

        for (int i = 0; i < line.length(); i++) {

            char character = line.charAt(i);

            if (character == '"') {

                if (insideQuotes
                        && i + 1 < line.length()
                        && line.charAt(i + 1) == '"') {

                    current.append('"');
                    i++;

                } else {
                    insideQuotes = !insideQuotes;
                }

            } else if (character == ',' && !insideQuotes) {

                values.add(current.toString());
                current.setLength(0);

            } else {
                current.append(character);
            }
        }

        values.add(current.toString());

        return values;
    }
}