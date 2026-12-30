package controller;

import datastore.DataStore;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.GridPane;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Tab;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import model.payment.CardPayment;
import model.payment.CashPayment;
import model.payment.Payment;
import model.payment.PaymentException;

import java.util.function.Consumer;
import java.util.function.Function;


/** @author Hassan Elbouchouari 22309226 */

public class PaymentController {
    public interface TicketAdapter {
        String getTicketId();
        String getPlateNumber();
        String getSpotId();
        double getHourlyRate();
        double getRateMultiplier();
        double calculateFee();
        boolean isPaid();
        boolean isClosed();
        void markAsPaid();
    }

    private final DataStore dataStore;
    private final ObservableList<Payment> tableItems = FXCollections.observableArrayList();
    private Function<String, TicketAdapter> ticketLookup;
    private Consumer<Payment> onPaymentCompleted;
    private TicketAdapter currentTicket;

    public PaymentController() {
        this.dataStore = DataStore.getInstance();
        this.tableItems.setAll(dataStore.getPayments());
    }

    public void setTicketLookup(Function<String, TicketAdapter> ticketLookup) {
        this.ticketLookup = ticketLookup;
    }

    public void setOnPaymentCompleted(Consumer<Payment> onPaymentCompleted) {
        this.onPaymentCompleted = onPaymentCompleted;
    }

    public Tab createPaymentTab() {
        Tab tab = new Tab("Payments");
        tab.setClosable(false);
        tab.setContent(buildView());
        return tab;
    }

    private Region buildView() {
        TextField ticketField = new TextField();
        ticketField.setPromptText("e.g. TKT-1024");
        Button loadTicketButton = new Button("Load Ticket");

        Label ticketMetaLabel = new Label("Ticket: none loaded");

        TextField amountField = new TextField();
        amountField.setPromptText("e.g. 15.00");

        ComboBox<String> methodBox = new ComboBox<>(
                FXCollections.observableArrayList("CASH", "CARD")
        );
        methodBox.setValue("CASH");

        TextField cashTenderedField = new TextField();
        cashTenderedField.setPromptText("Cash received");
        Label changeLabel = new Label("Change: $0.00");
        VBox cashBox = new VBox(6, new Label("Cash Tendered"), cashTenderedField, changeLabel);

        TextField cardNumberField = new TextField();
        cardNumberField.setPromptText("Card number (13-19 digits)");
        TextField cardHolderField = new TextField();
        cardHolderField.setPromptText("Cardholder name");
        TextField expiryField = new TextField();
        expiryField.setPromptText("MM/YY");
        PasswordField cvvField = new PasswordField();
        cvvField.setPromptText("CVV");

        GridPane cardGrid = new GridPane();
        cardGrid.setHgap(8);
        cardGrid.setVgap(8);
        cardGrid.add(new Label("Card #"), 0, 0);
        cardGrid.add(cardNumberField, 1, 0);
        cardGrid.add(new Label("Holder"), 0, 1);
        cardGrid.add(cardHolderField, 1, 1);
        cardGrid.add(new Label("Expiry"), 0, 2);
        cardGrid.add(expiryField, 1, 2);
        cardGrid.add(new Label("CVV"), 0, 3);
        cardGrid.add(cvvField, 1, 3);
        cardGrid.setVisible(false);
        cardGrid.setManaged(false);

        methodBox.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean isCard = "CARD".equals(newVal);
            cashBox.setVisible(!isCard);
            cashBox.setManaged(!isCard);
            cardGrid.setVisible(isCard);
            cardGrid.setManaged(isCard);
        });

        Label statusLabel = new Label();
        Label totalCollectedLabel = new Label(String.format("Total Collected: $%.2f", dataStore.getTotalCollected()));

        Button payButton = new Button("Process Payment");
        Button refundButton = new Button("Refund Selected");

        loadTicketButton.setOnAction(e -> {
            String ticketId = ticketField.getText().trim();
            if (ticketId.isEmpty()) {
                showAlert(Alert.AlertType.WARNING, "Missing Ticket", "Enter a ticket ID first.");
                return;
            }
            if (ticketLookup == null) {
                showAlert(Alert.AlertType.INFORMATION, "Manual Mode", "No ticket lookup wired; enter amount manually.");
                return;
            }

            TicketAdapter ticket = ticketLookup.apply(ticketId);
            if (ticket == null) {
                currentTicket = null;
                ticketMetaLabel.setText("Ticket: not found");
                payButton.setDisable(false);
                showAlert(Alert.AlertType.ERROR, "Ticket Not Found", "No ticket found for ID: " + ticketId);
                return;
            }

            currentTicket = ticket;
            amountField.setText(String.format("%.2f", ticket.calculateFee()));
            amountField.setEditable(false);
            ticketMetaLabel.setText(String.format(
                    "Plate: %s | Spot: %s | Rate: $%.2f x %.2f | Paid: %s | Closed: %s",
                    ticket.getPlateNumber(),
                    ticket.getSpotId(),
                    ticket.getHourlyRate(),
                    ticket.getRateMultiplier(),
                    ticket.isPaid(),
                    ticket.isClosed()
            ));

            boolean blocked = ticket.isPaid() || ticket.isClosed();
            payButton.setDisable(blocked);
            statusLabel.setText(blocked ? "Ticket is already paid or closed." : "Ticket loaded.");
        });

        HBox ticketRow = new HBox(8, ticketField, loadTicketButton);

        GridPane formGrid = new GridPane();
        formGrid.setHgap(10);
        formGrid.setVgap(10);
        formGrid.setPadding(new Insets(12));
        formGrid.add(new Label("Ticket ID:"), 0, 0);
        formGrid.add(ticketRow, 1, 0);
        formGrid.add(ticketMetaLabel, 1, 1);
        formGrid.add(new Label("Amount Due:"), 0, 2);
        formGrid.add(amountField, 1, 2);
        formGrid.add(new Label("Method:"), 0, 3);
        formGrid.add(methodBox, 1, 3);
        formGrid.add(cashBox, 0, 4, 2, 1);
        formGrid.add(cardGrid, 0, 4, 2, 1);

        HBox actions = new HBox(10, payButton, refundButton, totalCollectedLabel);
        actions.setPadding(new Insets(0, 12, 8, 12));

        TableView<Payment> historyTable = buildHistoryTable();

        payButton.setOnAction(e -> {
            try {
                if (currentTicket != null) {
                    if (currentTicket.isPaid()) {
                        throw new PaymentException("ALREADY_PAID", "Ticket is already paid.");
                    }
                    if (currentTicket.isClosed()) {
                        throw new PaymentException("TICKET_CLOSED", "Ticket is already closed.");
                    }
                }

                String ticketId = currentTicket != null ? currentTicket.getTicketId() : ticketField.getText().trim();
                String plate = currentTicket != null ? currentTicket.getPlateNumber() : "N/A";
                String spot = currentTicket != null ? currentTicket.getSpotId() : "N/A";
                double amountDue = currentTicket != null
                        ? currentTicket.calculateFee()
                        : parsePositiveDouble(amountField.getText(), "Amount due");

                Payment payment;
                if ("CASH".equals(methodBox.getValue())) {
                    double tendered = parsePositiveDouble(cashTenderedField.getText(), "Cash tendered");
                    payment = new CashPayment(ticketId, plate, spot, amountDue, tendered);
                } else {
                    payment = new CardPayment(
                            ticketId,
                            plate,
                            spot,
                            amountDue,
                            cardNumberField.getText(),
                            cardHolderField.getText(),
                            expiryField.getText(),
                            cvvField.getText()
                    );
                }

                dataStore.processPayment(payment);
                if (currentTicket != null) {
                    currentTicket.markAsPaid();
                    payButton.setDisable(true);
                    ticketMetaLabel.setText(ticketMetaLabel.getText().replace("Paid: false", "Paid: true"));
                }

                tableItems.setAll(dataStore.getPayments());
                totalCollectedLabel.setText(String.format("Total Collected: $%.2f", dataStore.getTotalCollected()));
                changeLabel.setText(String.format("Change: $%.2f", payment.getChangeGiven()));
                statusLabel.setText(String.format("Paid %s (Change: $%.2f)", payment.getPaymentId(), payment.getChangeGiven()));

                if (onPaymentCompleted != null) {
                    onPaymentCompleted.accept(payment);
                }
            } catch (PaymentException ex) {
                tableItems.setAll(dataStore.getPayments());
                statusLabel.setText("Error [" + ex.getErrorCode() + "]: " + ex.getMessage());
                showAlert(Alert.AlertType.ERROR, "Payment Failed", ex.getMessage());
            }
        });

        refundButton.setOnAction(e -> {
            Payment selected = historyTable.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showAlert(Alert.AlertType.WARNING, "No Selection", "Select a payment row to refund.");
                return;
            }
            try {
                dataStore.refundPayment(selected.getPaymentId());
                historyTable.refresh();
                totalCollectedLabel.setText(String.format("Total Collected: $%.2f", dataStore.getTotalCollected()));
                statusLabel.setText("Refunded " + selected.getPaymentId());
            } catch (PaymentException ex) {
                showAlert(Alert.AlertType.ERROR, "Refund Failed", ex.getMessage());
            }
        });

        VBox root = new VBox(8, formGrid, actions, statusLabel, historyTable);
        root.setPadding(new Insets(8));
        VBox.setVgrow(historyTable, Priority.ALWAYS);
        return root;
    }

    private TableView<Payment> buildHistoryTable() {
        TableView<Payment> table = new TableView<>(tableItems);

        TableColumn<Payment, String> idCol = new TableColumn<>("Payment ID");
        idCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPaymentId()));

        TableColumn<Payment, String> ticketCol = new TableColumn<>("Ticket");
        ticketCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTicketId()));

        TableColumn<Payment, String> plateCol = new TableColumn<>("Plate");
        plateCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPlateNumber()));

        TableColumn<Payment, String> spotCol = new TableColumn<>("Spot");
        spotCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSpotId()));

        TableColumn<Payment, String> methodCol = new TableColumn<>("Method");
        methodCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getMethodName()));

        TableColumn<Payment, String> dueCol = new TableColumn<>("Due");
        dueCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getAmountDue())));

        TableColumn<Payment, String> changeCol = new TableColumn<>("Change");
        changeCol.setCellValueFactory(c -> new SimpleStringProperty(String.format("$%.2f", c.getValue().getChangeGiven())));

        TableColumn<Payment, String> refCol = new TableColumn<>("Reference");
        refCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getReferenceMask()));

        TableColumn<Payment, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().name()));

        table.getColumns().addAll(idCol, ticketCol, plateCol, spotCol, methodCol, dueCol, changeCol, refCol, statusCol);
        return table;
    }

    private double parsePositiveDouble(String raw, String fieldName) throws PaymentException {
        try {
            double val = Double.parseDouble(raw.trim());
            if (val <= 0) {
                throw new PaymentException("INVALID_NUMBER", fieldName + " must be greater than 0.");
            }
            return val;
        } catch (NullPointerException | NumberFormatException ex) {
            throw new PaymentException("INVALID_NUMBER", "Enter a valid number for " + fieldName + ".");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}