import datastore.FileManager;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;
import view.ParkingSpotTab;
import view.PaymentTab;
import view.TicketTab;
import view.VehicleTab;

/**
 * Main class for the Parking Garage Management System.
 *
 * @author Hassan Elbouchouari 22309226 
 */

public class Main extends Application {

    private FileManager fileManager;

    @Override
    public void start(Stage primaryStage) {

        fileManager = new FileManager();

        try {
            fileManager.loadAll();
        } catch (Exception ex) {
            System.err.println("Error loading data: " + ex.getMessage());
        }

        TabPane tabPane = new TabPane();

        tabPane.getTabs().add(new VehicleTab());
        tabPane.getTabs().add(new ParkingSpotTab());
        tabPane.getTabs().add(new TicketTab());
        tabPane.getTabs().add(new PaymentTab());

        Scene scene = new Scene(tabPane, 1100, 700);

        var css = getClass().getResource("/style.css");

        if (css != null) {
             scene.getStylesheets().add(css.toExternalForm());
        }

        primaryStage.setTitle("Parking Garage Management System");
        primaryStage.setScene(scene);
        primaryStage.show();

        primaryStage.setTitle("Parking Garage Management System");
        primaryStage.setScene(scene);
        primaryStage.show();
        primaryStage.setOnCloseRequest(event -> {
            try {
                fileManager.saveAll();
            } catch (Exception ex) {
                System.err.println("Error saving data: " + ex.getMessage());
            }
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}