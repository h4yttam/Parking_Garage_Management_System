# Parking Garage Management System

A JavaFX desktop application developed for the **CMPE313 / ISYE313 Object-Oriented Programming project (Fall 2026–2027).**

The application manages four connected areas of a parking garage:

- Vehicle registration and management
- Parking spot management
- Parking ticket creation, closing, and fee calculation
- Cash and card payment processing

Application data is stored in CSV files. The project demonstrates object-oriented programming, MVC separation, the Singleton pattern, and the Observer pattern.

## Team 25

| Student ID | Team member | Main module | Shared responsibility |
|---|---|---|---|
| 22312336 | Laith Fararjeh | Vehicle Management | `DataStore` Singleton |
| 22311184 | Ikram Achir | Parking Spot Management | Observer Pattern |
| 22312046 | Haitam Bouzid | Parking Ticket Management | File I/O |
| 22309226 | Hassan Elbouchouari | Payment Management | Main window and `TabPane` |

## Technologies and Project Rules

- Java 25
- JavaFX 25 and JavaFX Controls
- CSV/text-file persistence using Java standard-library I/O
- `java.time` for ticket and payment dates
- Eclipse IDE project structure
- No database
- JavaFX is used for the graphical user interface; the remaining application logic uses the Java standard library.
- Custom JavaFX styling through `src/style.css`

The model classes contain the parking-domain data and business rules. JavaFX controls are kept in the view layer; the model package does not import JavaFX.

## Project Structure

```text
Parking_Garage_Management_System/
├── .settings/
│   ├── org.eclipse.core.resources.prefs
│   └── org.eclipse.jdt.core.prefs
├── data/
│   ├── vehicles.csv
│   ├── parking_spots.csv
│   ├── tickets.csv
│   └── payments.csv
├── src/
│   ├── controller/
│   │   ├── VehicleController.java
│   │   ├── ParkingSpotController.java
│   │   ├── TicketController.java
│   │   └── PaymentController.java
│   ├── datastore/
│   │   ├── DataStore.java
│   │   └── FileManager.java
│   ├── model/
│   │   ├── Describable.java
│   │   ├── vehicle/
│   │   │   ├── Vehicle.java
│   │   │   ├── Car.java
│   │   │   ├── Motorcycle.java
│   │   │   └── VehicleException.java
│   │   ├── parking/
│   │   │   ├── ParkingSpot.java
│   │   │   ├── RegularSpot.java
│   │   │   ├── ReservedSpot.java
│   │   │   └── ParkingSpotException.java
│   │   ├── ticket/
│   │   │   ├── ParkingTicket.java
│   │   │   ├── HourlyTicket.java
│   │   │   ├── DailyTicket.java
│   │   │   └── TicketException.java
│   │   └── payment/
│   │       ├── Payment.java
│   │       ├── CashPayment.java
│   │       ├── CardPayment.java
│   │       └── PaymentException.java
│   ├── observer/
│   │   ├── DataObserver.java
│   │   └── Subject.java
│   ├── view/
│   │   ├── VehicleTab.java
│   │   ├── ParkingSpotTab.java
│   │   ├── TicketTab.java
│   │   └── PaymentTab.java
│   ├── Main.java
│   └── style.css
├── UML/
│   └── ParkingGarage_UML.png
├── .classpath
├── .gitignore
├── .project
└── README.md
```

## How the Application Works

1. **Register vehicles:** A vehicle is registered as either a `Car` or a `Motorcycle`.
2. **Create parking spots:** A spot is either a `RegularSpot` or a `ReservedSpot`.
3. **Issue a ticket:** The user selects a registered vehicle, an available compatible spot, and a ticket type (`Hourly` or `Daily`). The ticket stores references to the actual `Vehicle` and `ParkingSpot` objects.
4. **Close the ticket:** Closing records the exit time and releases the parking spot.
5. **Calculate the parking fee:** The selected ticket subclass calculates its own fee.
6. **Process payment:** A closed, unpaid ticket can be paid using cash or card. A successful payment marks the ticket as paid.
7. **Persist the data:** `FileManager` loads CSV data when the application starts and saves the data when the main window closes.

## Main Business Rules

### Vehicles and Rates

- Vehicle IDs, plate numbers, and brands must not be empty.
- Plate numbers are normalized to uppercase and cannot contain spaces.
- A car supports 2–5 doors. Its hourly rate starts at 10.00 and adds 1.50 for each door above two.
- A motorcycle supports an engine capacity from 1 to 2500 cc. Its hourly rate is 50% of the base rate up to 250 cc, and 75% above 250 cc.
- Vehicle IDs and plate numbers must be unique in the `DataStore`.

### Parking Spots

- A regular spot accepts a non-null vehicle when the spot is available.
- A reserved spot accepts only a vehicle whose normalized plate number matches the reserved plate number.
- A regular spot has a rate multiplier of `1.0`; a reserved spot has a multiplier of `1.5`.
- An occupied spot cannot be occupied again or deleted.
- Closing a ticket releases its spot.

### Tickets and Fees

- A ticket must reference a registered vehicle and a registered parking spot.
- Exit time must be later than entry time.
- A ticket cannot be closed more than once.
- An hourly ticket charges for every started hour, with a minimum of one hour.
- A daily ticket charges for every started 24-hour period. The daily rate is eight times the vehicle's hourly rate.
- Both ticket types apply the parking spot's rate multiplier and round the fee to two decimal places.
- A ticket's fee is the parking fee only; payment processing fees are calculated separately.
- The Ticket tab displays expected revenue from closed, unpaid tickets. `DataStore.getExpectedRevenue()` calculates this by iterating over the `ParkingTicket` collection and calling the overridden `calculateFee()` method.

### Payments

- Only a registered, closed, unpaid ticket can be paid.
- A ticket cannot be paid twice.
- `ticketFee` is the ticket's calculated parking fee.
- Cash payments have a processing fee of `0.00`.
- Card payments add a processing fee of 2.5% of the ticket fee, rounded to two decimal places.
- `totalAmount` is the ticket fee plus the processing fee, rounded to two decimal places.
- A card payment stores only the last four digits. The value must contain exactly four digits.
- A successful payment changes the ticket's paid status and records the payment as `Completed`.
- Completed payment records cannot be deleted in the current implementation. The Payment tab's Delete action therefore reports that completed payments cannot be deleted; it does not reverse or refund a payment.

## UML Class Diagram

The following diagram illustrates the main classes, interfaces, inheritance relationships, and architecture of the Parking Garage Management System.

![Parking Garage Management System UML](UML/ParkingGarage_UML.png)

## Data Files

The application uses these files inside the `data/` directory:

| File | Stored records |
|---|---|
| `vehicles.csv` | Vehicle type, ID, plate number, brand, and car doors or motorcycle engine capacity |
| `parking_spots.csv` | Spot type, ID, and reserved-spot reservation name and plate number |
| `tickets.csv` | Ticket type and ID, vehicle ID, spot ID, entry time, exit time, and paid status |
| `payments.csv` | Payment type and ID, ticket ID, ticket fee, processing fee, total amount, payment date, status, and card last four digits |

Relationships are saved using object IDs. During loading, vehicles and parking spots are loaded before tickets, and tickets are loaded before payments so that references can be reconstructed.

A missing CSV file is treated as an empty data source. Invalid individual records are reported to the error output and skipped rather than terminating the whole load operation.

## Running the Project in Eclipse

### Requirements

- JDK 25
- JavaFX SDK 25
- Eclipse IDE for Java Developers

### Setup

1. Install JDK 25 and configure it in Eclipse.
2. Download and extract the JavaFX SDK 25.
3. Import the project folder into Eclipse as an existing Java project.
4. Configure JDK 25 as the project's JRE.
5. Add the JavaFX SDK libraries to the project's build path. The provided `.classpath` references an Eclipse User Library named `JavaFX-25`; create this library under **Window → Preferences → Java → Build Path → User Libraries** and add all JAR files from the JavaFX SDK's `lib` directory.
6. Open the Run Configurations for `Main.java` and add the following VM arguments, replacing the path with the location of your JavaFX SDK:

   ```text
   --module-path "PATH_TO_JAVAFX_SDK/lib" --add-modules javafx.controls --enable-native-access=javafx.graphics
   ```

7. Set the working directory to the project root, where the `data/` directory is located.
8. Run `Main.java` as a Java application.

**Note:** JavaFX SDK paths depend on the local installation and must be configured separately on each computer. The JDK and JavaFX SDK are not included in this repository.

The `data/` directory must remain in the project root because the application reads and writes its CSV files using relative paths.

## Architecture

The project follows a simple MVC structure:

- **Model:** `Vehicle`, `ParkingSpot`, `ParkingTicket`, `Payment`, their subclasses, and their custom exceptions contain the domain state and business rules.
- **View:** The four JavaFX tab classes display forms and tables and handle user actions.
- **Controller:** The four controller classes connect view actions to the `DataStore` and model objects.
- **Data storage:** `DataStore` holds the in-memory collections. `FileManager` reads and writes CSV files.
- **Observer:** `DataStore` notifies registered observers when vehicles, spots, tickets, or payments change, allowing the relevant tabs to refresh.

`Describable` is implemented by `Vehicle` and `ParkingSpot`.

## Requirement Map (R1–R11)

The following table identifies the source files and methods where each course requirement is implemented.

| Requirement | Where to find it |
|---|---|
| **R1 – Encapsulation** | Private attributes and validation in `model/vehicle/Vehicle.java`: constructor, `setBrand()`, `setVehicleId()`, and `setPlateNumber()`; `model/vehicle/Car.java`: constructor and `setNumberOfDoors()`; `model/vehicle/Motorcycle.java`: constructor and `setEngineCapacity()`; `model/parking/ParkingSpot.java`: constructor and `setSpotId()`; `model/parking/ReservedSpot.java`: constructor, `setReservationName()`, and `setReservedPlateNumber()`; `model/ticket/ParkingTicket.java`: constructor and `closeTicket()`; `model/payment/Payment.java` and `CardPayment.java`: constructors and validation. |
| **R2 – Inheritance and Abstraction** | `model/vehicle/Vehicle.java` → `Car.java`, `Motorcycle.java`; `model/parking/ParkingSpot.java` → `RegularSpot.java`, `ReservedSpot.java`; `model/ticket/ParkingTicket.java` → `HourlyTicket.java`, `DailyTicket.java`; `model/payment/Payment.java` → `CashPayment.java`, `CardPayment.java`. Subclasses implement or override abstract methods such as `getHourlyRate()`, `canAccommodate()`, `calculateFee()`, and `processPayment()`. |
| **R3 – Polymorphism** | `datastore/DataStore.java`, `getExpectedRevenue()`: iterates over the `ArrayList<ParkingTicket>` and calls `ticket.calculateFee()`, executing the appropriate overridden method in `HourlyTicket` or `DailyTicket`. |
| **R4 – Interface** | `model/Describable.java`, `getDescription()`; implemented by `model/vehicle/Vehicle.java` and `model/parking/ParkingSpot.java`. |
| **R5 – Collections and Generics** | `datastore/DataStore.java`: typed `ArrayList` collections for vehicles, parking spots, tickets, payments, and observers; typed `HashMap` collections for retrieving vehicles, spots, tickets, and payments by ID. |
| **R6 – Exceptions** | Custom exceptions: `model/vehicle/VehicleException.java`, `model/parking/ParkingSpotException.java`, `model/ticket/TicketException.java`, and `model/payment/PaymentException.java`. They are thrown by model and controller operations and caught in `view/VehicleTab.java`, `ParkingSpotTab.java`, `TicketTab.java`, and `PaymentTab.java`, where error alerts are displayed. |
| **R7 – File I/O** | `datastore/FileManager.java`: `loadAll()`, `saveAll()`, `loadVehicles()`, `saveVehicles()`, `loadParkingSpots()`, `saveParkingSpots()`, `loadTickets()`, `saveTickets()`, `loadPayments()`, and `savePayments()`. |
| **R8 – JavaFX GUI** | `Main.java`, `start()`: creates the main window and `TabPane`, adding `VehicleTab`, `ParkingSpotTab`, `TicketTab`, and `PaymentTab`. Each tab uses JavaFX controls and lambda event handlers, for example `VehicleTab.java`, `setOnAction()` handlers and `onAdd()`. |
| **R9 – MVC** | `model/`: domain classes and business rules; `view/`: JavaFX tabs and user interface; `controller/`: `VehicleController`, `ParkingSpotController`, `TicketController`, and `PaymentController`; `datastore/DataStore.java`: shared application data. |
| **R10 – Singleton and Observer** | `datastore/DataStore.java`: private constructor and `getInstance()` implement Singleton. `DataStore` implements `observer/Subject.java` through `addObserver()`, `removeObserver()`, and `notifyObservers()`. The four view tabs register observers through their controllers and refresh when data changes. |
| **R11 – UML Class Diagram** | `UML/ParkingGarage_UML.png`: documents the project's classes, attributes, methods, inheritance, interface implementation, and principal associations. |
---

**Course:** CMPE313 / ISYE313 — Object-Oriented Programming  
**Semester:** Fall 2026–2027  
**Team:** 25