package view;

import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.parking.*;
import controller.ParkingSpotController;

/** @author Ikram Achir 22311184 */
public class ParkingSpotTab extends Tab {
    private final TextField reservationNameField = new TextField();
    private final TextField reservedPlateField = new TextField();
    private final ParkingSpotController controller;
    private final TableView<ParkingSpot> table = new TableView<>();
    private final TextField idField = new TextField();
    private final ComboBox<String> typeBox = new ComboBox<>();

    public ParkingSpotTab() {
        super("Parking Spots");
        setClosable(false);
        controller = new ParkingSpotController();

        idField.setPromptText("Spot ID");
        reservationNameField.setPromptText("Reservation name");
        reservedPlateField.setPromptText("Reserved vehicle plate");
        typeBox.getItems().addAll("Regular", "Reserved");
        typeBox.setValue("Regular");
        reservationNameField.setVisible(false);
        reservationNameField.setManaged(false);
        reservedPlateField.setVisible(false);
        reservedPlateField.setManaged(false);

        typeBox.setOnAction(e -> {boolean reserved = "Reserved".equals(typeBox.getValue());

        reservationNameField.setVisible(reserved);
        reservationNameField.setManaged(reserved);

         reservedPlateField.setVisible(reserved);
        reservedPlateField.setManaged(reserved);
          if (!reserved) {
        reservationNameField.clear();
        reservedPlateField.clear();
        }
    });

        TableColumn<ParkingSpot, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSpotId()));
        TableColumn<ParkingSpot, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClass().getSimpleName()));
        TableColumn<ParkingSpot, String> freeCol = new TableColumn<>("Available");
        freeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isOccupied() ? "No": "Yes" ));
        TableColumn<ParkingSpot, String> reservationCol =new TableColumn<>("Reservation Name");

        reservationCol.setCellValueFactory(d -> {
        ParkingSpot spot = d.getValue();

        if (spot instanceof ReservedSpot) {
        return new SimpleStringProperty(
                ((ReservedSpot) spot).getReservationName());
        }

    return new SimpleStringProperty("-");
    });

    TableColumn<ParkingSpot, String> plateCol =
        new TableColumn<>("Reserved Plate");

    plateCol.setCellValueFactory(d -> {
        ParkingSpot spot = d.getValue();

    if (spot instanceof ReservedSpot) {
        return new SimpleStringProperty(
                ((ReservedSpot) spot).getReservedPlateNumber());
    }

    return new SimpleStringProperty("-");
    });
        table.getColumns().add(idCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(freeCol);
        table.getColumns().add(reservationCol);
        table.getColumns().add(plateCol);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> onAdd());
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> onDelete());

       HBox form = new HBox(10, idField, typeBox,reservationNameField, reservedPlateField, addButton, deleteButton);
        setContent(new VBox(10, form, table));
        controller.addObserver(dataType -> {
     if ("spots".equals(dataType)) {
        refresh();
    }
    });
        refresh();
    }

   private void onAdd() {
    try {
        controller.addParkingSpot(
                typeBox.getValue(),
                idField.getText(),
                reservationNameField.getText(),
                reservedPlateField.getText()
        );

        idField.clear();
        reservationNameField.clear();
        reservedPlateField.clear();

    } catch (ParkingSpotException ex) {
        showError(ex.getMessage());
    }
    }

   private void onDelete() {
    ParkingSpot selected = table.getSelectionModel().getSelectedItem();

    if (selected == null) {
        showError("Select a spot first");
        return;
    }

    try {
        controller.deleteParkingSpot(selected.getSpotId());
    } catch (ParkingSpotException ex) {
        showError(ex.getMessage());
    }
    }

    public void refresh() {
    table.getItems().setAll(controller.getParkingSpots());
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
