package view;

import controller.TicketController;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.beans.property.SimpleStringProperty;
import model.ticket.ParkingTicket;
import model.ticket.TicketException;
import model.vehicle.Vehicle;
import model.parking.ParkingSpot;
import model.vehicle.VehicleException;
import model.parking.ParkingSpotException;

/**
 * @author Haitam Bouzid 22312046
 */

public class TicketTab extends Tab{
    
    private final TicketController controller;
    private final ComboBox<String> typeBox = new ComboBox<>();
    private final TextField idField = new TextField();
    private final ComboBox<Vehicle> vehicleBox = new ComboBox<>();
    private final ComboBox<ParkingSpot> spotBox = new ComboBox<>();
    private final TableView<ParkingTicket> table = new TableView<>();
    private final Label revenueLabel = new Label("Expected revenue : 0.0");

    public TicketTab() {
        super("Ticket Management");
        setClosable(false);

        controller = new TicketController();

        typeBox.getItems().addAll("Hourly","Daily");
        typeBox.setValue("Hourly");
        idField.setPromptText("Ticket ID");
        vehicleBox.setPromptText("Select vehicle");
        spotBox.setPromptText("Select parking spot");

        TableColumn<ParkingTicket, String> idCol = new TableColumn<>("Ticket ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTicketId()));

        TableColumn<ParkingTicket, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTicketType()));

        TableColumn<ParkingTicket, String> vehicleCol = new TableColumn<>("Vehicle");
        vehicleCol.setCellValueFactory(d ->  new SimpleStringProperty(d.getValue().getVehicle().getVehicleId()));

        TableColumn<ParkingTicket, String> spotCol = new TableColumn<>("Spot");
        spotCol.setCellValueFactory(d ->
                new SimpleStringProperty(d.getValue().getParkingSpot().getSpotId()));

        TableColumn<ParkingTicket, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d ->
                new SimpleStringProperty(
                        d.getValue().isClosed() ? "Closed" : "Open"));

        TableColumn<ParkingTicket, String> feeCol = new TableColumn<>("Fee");
        feeCol.setCellValueFactory(d -> {
            ParkingTicket ticket = d.getValue();

            if (!ticket.isClosed()) {
                return new SimpleStringProperty("Not closed");
            }

            try {
                return new SimpleStringProperty(
                        String.format("%.2f", ticket.calculateFee()));
            } catch (TicketException ex) {
                return new SimpleStringProperty("Error");
            }
        });

        table.getColumns().add(idCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(vehicleCol);
        table.getColumns().add(spotCol);
        table.getColumns().add(statusCol);
        table.getColumns().add(feeCol);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> onAdd());

        Button closeButton = new Button("Close");
        closeButton.setOnAction(e -> onClose());

        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> onDelete());

        HBox form = new HBox(10,
                idField, typeBox, vehicleBox, spotBox,
                addButton, closeButton, deleteButton);

        setContent(new VBox(10, form, table, revenueLabel));

        controller.addObserver(dataType -> {
        if ("tickets".equals(dataType)|| "spots".equals(dataType)|| "vehicles".equals(dataType)) {
        refresh();
        }
        });

        refresh();

    }
        private void onAdd() {
        Vehicle vehicle = vehicleBox.getValue();
        ParkingSpot spot = spotBox.getValue();

        if (vehicle == null || spot == null) {
            showError("Select a vehicle and a parking spot.");
            return;
        }

        try {
            controller.addTicket(
                    typeBox.getValue(),
                    idField.getText(),
                    vehicle.getVehicleId(),
                    spot.getSpotId()
            );

            idField.clear();

         } catch (TicketException | VehicleException | ParkingSpotException ex) {
            showError(ex.getMessage());
        }
    }

    private void onClose() {
        ParkingTicket selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a ticket first.");
            return;
        }

        try {
            controller.closeTicket(selected.getTicketId());
        } catch (TicketException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        ParkingTicket selected = table.getSelectionModel().getSelectedItem();

        if (selected == null) {
            showError("Select a ticket first.");
            return;
        }

        try {
            controller.deleteTicket(selected.getTicketId());
        } catch (TicketException ex) {
            showError(ex.getMessage());
        }
    }

    public void refresh() {
        table.getItems().setAll(controller.getTickets());

        vehicleBox.getItems().setAll(controller.getVehicles());
        spotBox.getItems().setAll(controller.getParkingSpots());

        try {
            revenueLabel.setText(String.format(
                    "Expected revenue: %.2f",
                    controller.getExpectedRevenue()));
        } catch (TicketException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }

}
