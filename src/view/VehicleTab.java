package view;

import controller.VehicleController;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.Tab;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.vehicle.Vehicle;
import model.vehicle.VehicleException;



  @author Laith Fararjeh

public class VehicleTab extends Tab {
    private ComboBox<String> typeBox = new ComboBox<>();
    private TextField idField = new TextField();
    private TextField plateField = new TextField();
    private TextField brandField = new TextField();
    private Label extraLabel = new Label("Number of doors:");
    private TextField extraField = new TextField();
    private ListView<Vehicle> vehicleList = new ListView<>();

    private VehicleController controller;

    public VehicleTab() {
        controller = new VehicleController();

        setText("Vehicle Management");
        setClosable(false);

        typeBox.getItems().addAll("Car", "Motorcycle");
        typeBox.setValue("Car");
        typeBox.setOnAction(e -> onTypeChanged());

        idField.setPromptText("Enter vehicle ID");
        plateField.setPromptText("Enter plate number");
        brandField.setPromptText("Enter brand");
        extraField.setPromptText("Enter a whole number");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Type:"), 0, 0);
        form.add(typeBox, 1, 0);
        form.add(new Label("Vehicle ID:"), 0, 1);
        form.add(idField, 1, 1);
        form.add(new Label("Plate number:"), 0, 2);
        form.add(plateField, 1, 2);
        form.add(new Label("Brand:"), 0, 3);
        form.add(brandField, 1, 3);
        form.add(extraLabel, 0, 4);
        form.add(extraField, 1, 4);

        Button addButton = new Button("Add");
        addButton.setOnAction(e -> onAdd());
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> onDelete());
        HBox buttons = new HBox(10, addButton, deleteButton);

        vehicleList.setPrefHeight(250);
        VBox root = new VBox(10, form, buttons, vehicleList);
        root.setPadding(new Insets(10));
        setContent(root);

        // Observer: the list reloads whenever vehicle data changes.
        controller.addObserver(dataType -> {
            if ("vehicles".equals(dataType)) {
                refresh();
            }
        });
        refresh();
    }

    private void onTypeChanged() {
        if ("Car".equals(typeBox.getValue())) {
            extraLabel.setText("Number of doors:");
        } else {
            extraLabel.setText("Engine capacity (cc):");
        }
        extraField.clear();
    }

    private void onAdd() {
        try {
            int number = Integer.parseInt(extraField.getText().trim());
            controller.addVehicle(typeBox.getValue(), idField.getText(),
                    plateField.getText(), brandField.getText(), number);
            clearForm();
        } catch (NumberFormatException ex) {
            showError("Doors / engine capacity must be a whole number.");
        } catch (VehicleException ex) {
            showError(ex.getMessage());
        }
    }

    private void onDelete() {
        Vehicle selected = vehicleList.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showError("Select a vehicle to delete.");
            return;
        }
        try {
            controller.deleteVehicle(selected.getVehicleId());
        } catch (VehicleException ex) {
            showError(ex.getMessage());
        }
    }

    /** Reloads the list from the DataStore. */
    public void refresh() {
        vehicleList.getItems().setAll(controller.getVehicles());
    }

    private void clearForm() {
        idField.clear();
        plateField.clear();
        brandField.clear();
        extraField.clear();
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
