
package view;

import controller.PaymentController;
import javafx.beans.property.SimpleStringProperty;
import javafx.geometry.Insets;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import model.payment.CardPayment;
import model.payment.Payment;
import model.payment.PaymentException;
import model.ticket.ParkingTicket;
import observer.DataObserver;

/**
 * JavaFX interface for payment management.
 *
 * @author Hassan Elbouchouari 22309226 
 */
public class PaymentTab extends javafx.scene.control.Tab {

    private final PaymentController controller;

    private final ComboBox<ParkingTicket> ticketBox = new ComboBox<>();
    private final ComboBox<String> methodBox = new ComboBox<>();

    private final TextField cardDigitsField = new TextField();

    private final Label ticketFeeLabel = new Label("Ticket fee: 0.00");
    private final Label processingFeeLabel = new Label("Processing fee: 0.00");
    private final Label totalAmountLabel = new Label("Total amount: 0.00");

    private final TableView<Payment> table = new TableView<>();

    public PaymentTab() {
        super("Payment Management");

        controller = new PaymentController();

        setClosable(false);

        ticketBox.setPromptText("Select a closed, unpaid ticket");

        methodBox.getItems().addAll("Cash", "Card");
        methodBox.setValue("Cash");

        cardDigitsField.setPromptText("Last four card digits");
        cardDigitsField.setVisible(false);
        cardDigitsField.setManaged(false);

        ticketBox.setOnAction(e -> updateFeeInformation());

        methodBox.setOnAction(e -> {
        boolean isCard = "Card".equals(methodBox.getValue());

        cardDigitsField.setVisible(isCard);
         cardDigitsField.setManaged(isCard);

          updateFeeInformation();
        });

        createTable();

        Button processButton = new Button("Process Payment");
        processButton.setOnAction(e -> onProcessPayment());
        Button deleteButton = new Button("Delete");
        deleteButton.setOnAction(e -> onDelete());

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("Ticket:"), 0, 0);
        form.add(ticketBox, 1, 0);

        form.add(new Label("Payment method:"), 0, 1);
        form.add(methodBox, 1, 1);

        form.add(new Label("Card digits:"), 0, 2);
        form.add(cardDigitsField, 1, 2);

        HBox feeInformation = new HBox(
                20,
                ticketFeeLabel,
                processingFeeLabel,
                totalAmountLabel
        );

       HBox buttons = new HBox(10, processButton, deleteButton);

        VBox root = new VBox(10,form,buttons,feeInformation,table);
        root.setPadding(new Insets(10));

        setContent(root);

        controller.addObserver(new DataObserver() {
            @Override
            public void onDataChanged(String dataType) {
                if ("payments".equals(dataType)
                        || "tickets".equals(dataType)) {
                    refresh();
                }
            }
        });

        refresh();
    }

    private void createTable() {

        TableColumn<Payment, String> idCol =
                new TableColumn<>("Payment ID");

        idCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getPaymentId()
                ));

        TableColumn<Payment, String> ticketCol =
                new TableColumn<>("Ticket ID");

        ticketCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getTicket().getTicketId()
                ));

        TableColumn<Payment, String> methodCol =
                new TableColumn<>("Method");

        methodCol.setCellValueFactory(data -> {
            Payment payment = data.getValue();

            String method = payment instanceof CardPayment
                    ? "Card" : "Cash";

            return new SimpleStringProperty(method);
        });

        TableColumn<Payment, String> ticketFeeCol =
                new TableColumn<>("Ticket Fee");

        ticketFeeCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.format("%.2f",
                                data.getValue().getTicketFee())
                ));

        TableColumn<Payment, String> processingFeeCol =
                new TableColumn<>("Processing Fee");

        processingFeeCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.format("%.2f",
                                data.getValue().getProcessingFee())
                ));

        TableColumn<Payment, String> totalAmountCol =
                new TableColumn<>("Total Amount");

        totalAmountCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        String.format("%.2f",
                                data.getValue().getTotalAmount())
                ));

        TableColumn<Payment, String> dateCol =
                new TableColumn<>("Payment Date");

        dateCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getPaymentDate().toString()
                ));

        TableColumn<Payment, String> statusCol =
                new TableColumn<>("Status");

        statusCol.setCellValueFactory(data ->
                new SimpleStringProperty(
                        data.getValue().getPaymentStatus()
                ));

        table.getColumns().add(idCol);
        table.getColumns().add(ticketCol);
        table.getColumns().add(methodCol);
        table.getColumns().add(ticketFeeCol);
        table.getColumns().add(processingFeeCol);
        table.getColumns().add(totalAmountCol);
        table.getColumns().add(dateCol);
        table.getColumns().add(statusCol);
    }

    private void onProcessPayment() {

        ParkingTicket ticket = ticketBox.getValue();

        if (ticket == null) {
            showError("Select a ticket first.");
            return;
        }

        try {

            if ("Cash".equals(methodBox.getValue())) {

                controller.processCashPayment(
                        ticket.getTicketId()
                );

            } else if ("Card".equals(methodBox.getValue())) {

                controller.processCardPayment(ticket.getTicketId(),cardDigitsField.getText().trim());

            } else {
                showError("Select a valid payment method.");
                return;
            }

        cardDigitsField.clear();
        ticketBox.getSelectionModel().clearSelection();
        ticketBox.setValue(null);

            showInformation("Payment completed successfully.");

            refresh();

        } catch (PaymentException ex) {
            showError(ex.getMessage());
        }
    }
    private void onDelete() {
    Payment selected = table.getSelectionModel().getSelectedItem();

    if (selected == null) {
        showError("Select a payment first.");
        return;
    }

    try {
        controller.deletePayment(selected.getPaymentId());

        }catch (PaymentException ex) {
        showError(ex.getMessage());
        }
        }
    public void refresh() {

        table.getItems().setAll(controller.getPayments());

        ticketBox.getItems().setAll(controller.getTickets().stream().filter(ticket -> ticket.isClosed() && !ticket.isPaid()).toList()
        );

        updateFeeInformation();
    }

    private void updateFeeInformation() {

        ParkingTicket ticket = ticketBox.getValue();

        if (ticket == null) {
            ticketFeeLabel.setText("Ticket fee: 0.00");
            processingFeeLabel.setText("Processing fee: 0.00");
            totalAmountLabel.setText("Total amount: 0.00");
            return;
        }

        try {
            double ticketFee = ticket.calculateFee();

            double processingFee = "Card".equals(methodBox.getValue())
                    ? Math.round(ticketFee * 0.025 * 100.0) / 100.0
                    : 0.0;

           double totalAmount =  Math.round((ticketFee + processingFee) * 100.0) / 100.0;

            ticketFeeLabel.setText(
                    String.format("Ticket fee: %.2f", ticketFee));

            processingFeeLabel.setText(
                    String.format("Processing fee: %.2f", processingFee));

            totalAmountLabel.setText(
                    String.format("Total amount: %.2f", totalAmount));

        } catch (model.ticket.TicketException ex) {
            showError(ex.getMessage());
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Payment Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInformation(String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Payment");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
