package view;

import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import model.*;

/** @author Ikram Achir 22311184 */
public class ParkingSpotTab extends Tab {
    private final List<ParkingSpot> spots;
    private final TableView<ParkingSpot> table = new TableView<>();
    private final TextField idField = new TextField();
    private final ComboBox<String> typeBox = new ComboBox<>();

    public ParkingSpotTab(List<ParkingSpot> spots) {
        super("Parking Spots");
        this.spots = spots;
        setClosable(false);

        idField.setPromptText("Spot ID");
        typeBox.getItems().addAll("Car", "Motorcycle");
        typeBox.setValue("Car");

        TableColumn<ParkingSpot, String> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getSpotId()));
        TableColumn<ParkingSpot, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getClass().getSimpleName()));
        TableColumn<ParkingSpot, String> freeCol = new TableColumn<>("Available");
        freeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().isAvailable() ? "Yes" : "No"));
        table.getColumns().add(idCol);
        table.getColumns().add(typeCol);
        table.getColumns().add(freeCol);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> onAdd());
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> onDelete());

        HBox form = new HBox(10, idField, typeBox, addButton, deleteButton);
        setContent(new VBox(10, form, table));
        refresh();
    }

    private void onAdd() {
        try {
            ParkingSpot spot = typeBox.getValue().equals("Car")
                    ? new CarSpot(idField.getText())
                    : new MotorcycleSpot(idField.getText());
            for (ParkingSpot s : spots) {
                if (s.getSpotId().equalsIgnoreCase(spot.getSpotId())) {
                    throw new InvalidParkingSpotException("Spot ID already exists");
                }
            }
            spots.add(spot);
            idField.clear();
            refresh();
        } catch (InvalidParkingSpotException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        ParkingSpot selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a spot first");
        } else if (!selected.isAvailable()) {
            showError("Cannot delete an occupied spot");
        } else {
            spots.remove(selected);
            refresh();
        }
    }

    public void refresh() {
        table.getItems().setAll(spots);
    }

    private void showError(String message) {
        new Alert(Alert.AlertType.ERROR, message).showAndWait();
    }
}
