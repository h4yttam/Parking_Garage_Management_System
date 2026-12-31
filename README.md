# Parking Garage Management System

A JavaFX desktop application developed for the **CMPE313 / ISYE313 Object-Oriented Programming project (Fall 2026–2027).**

The application manages four connected areas of a parking garage:

- Vehicle registration and management
- Parking spot management
- Parking ticket creation, closing, and fee calculation
- Cash and card payment processing

Application data is stored in CSV files. The project uses Java, JavaFX, object-oriented programming, MVC separation, a Singleton `DataStore`, and the Observer pattern. It does not use a database or third-party libraries.

## Team 25

| Student ID | Team member | Main module | Shared responsibility |
|---|---|---|---|
| 22312336 | Laith Fararjeh | Vehicle Management | `DataStore` Singleton |
| 22311184 | Ikram Achir | Parking Spot Management | Observer Pattern |
| 22312046 | Haitam Bouzid | Parking Ticket Management | File I/O |
| 22309226 | Hassan Elbouchouari | Payment Management | Main window and `TabPane` |



## Technologies and project rules

- Java and JavaFX
- JavaFX Controls
- CSV/text-file persistence using Java standard-library I/O
- `java.time` for ticket and payment dates
- Eclipse project structure
- No database and no third-party libraries
- Custom JavaFX styling through `src/style.css` 

The model classes contain the parking-domain data and business rules. JavaFX controls are kept in the view layer; the model package does not import JavaFX.

## Project structure

```text
Parking_Garage_Management_System/
├── data/
│   ├── vehicles.csv
│   ├── parking_spots.csv
│   ├── tickets.csv
│   └── payments.csv
├── src/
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
│   ├── controller/
│   │   ├── VehicleController.java
│   │   ├── ParkingSpotController.java
│   │   ├── TicketController.java
│   │   └── PaymentController.java
│   ├── datastore/
│   │   ├── DataStore.java
│   │   └── FileManager.java
│   ├── observer/
│   │   ├── DataObserver.java
│   │   └── Subject.java
│   ├── view/
│   │   ├── VehicleTab.java
│   │   ├── ParkingSpotTab.java
│   │   ├── TicketTab.java
│   │   └── PaymentTab.java
│   └── Main.java
│   └── style.css
├── UML/
│   └── ParkingGarage_UML.png
└── README.md
```

## How the application works

1. **Register vehicles.** A vehicle is registered as either a `Car` or a `Motorcycle`.
2. **Create parking spots.** A spot is either a `RegularSpot` or a `ReservedSpot`.
3. **Issue a ticket.** The user selects a registered vehicle, an available compatible spot, and a ticket type (`Hourly` or `Daily`). The ticket stores references to the actual `Vehicle` and `ParkingSpot` objects.
4. **Close the ticket.** Closing records the exit time and releases the parking spot.
5. **Calculate the parking fee.** The selected ticket subclass calculates its own fee.
6. **Process payment.** A closed, unpaid ticket can be paid using cash or card. A successful payment marks the ticket as paid.
7. **Persist the data.** `FileManager` loads CSV data when the application starts and saves the data when the main window closes.

## Main business rules

### Vehicles and rates

- Vehicle IDs, plate numbers, and brands must not be empty.
- Plate numbers are normalized to uppercase and cannot contain spaces.
- A car supports 2–5 doors. Its hourly rate starts at 10.00 and adds 1.50 for each door above two.
- A motorcycle supports an engine capacity from 1 to 2500 cc. Its hourly rate is 50% of the base rate up to 250 cc, and 75% above 250 cc.
- Vehicle IDs and plate numbers must be unique in the `DataStore`.

### Parking spots

- A regular spot accepts a non-null vehicle when the spot is available.
- A reserved spot accepts only a vehicle whose normalized plate number matches the reserved plate number.
- A regular spot has a rate multiplier of `1.0`; a reserved spot has a multiplier of `1.5`.
- An occupied spot cannot be occupied again or deleted.
- Closing a ticket releases its spot.

### Tickets and fees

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

## Data files

The application uses these files inside the `data/` directory:

| File | Stored records |
|---|---|
| `vehicles.csv` | Vehicle type, ID, plate number, brand, and car doors or motorcycle engine capacity |
| `parking_spots.csv` | Spot type, ID, and reserved-spot reservation name and plate number |
| `tickets.csv` | Ticket type and ID, vehicle ID, spot ID, entry time, exit time, and paid status |
| `payments.csv` | Payment type and ID, ticket ID, ticket fee, processing fee, total amount, payment date, status, and card last four digits |

Relationships are saved using object IDs. During loading, vehicles and parking spots are loaded before tickets, and tickets are loaded before payments so that references can be reconstructed.

A missing CSV file is treated as an empty data source. Invalid individual records are reported to the error output and skipped rather than terminating the whole load operation.

## Running the project in Eclipse

1. Make sure a JDK and a compatible JavaFX SDK are installed.
2. Open Eclipse and import the project folder as an existing Java project.
3. Configure the JavaFX library / JavaFX Controls module for the project. The exact VM arguments depend on where the JavaFX SDK is installed on the computer.
4. Confirm that the `src` folder is on the build path.
5. Run `src/Main.java` as a Java application.
6. Keep the `data/` directory in the project working directory. The application reads from it at startup and saves to it when the main window is closed.

The project plan specifically requires a final run in Eclipse on a lab computer. The README does not claim that this environment test has been completed.

## Architecture

The project follows a simple MVC structure:

- **Model:** `Vehicle`, `ParkingSpot`, `ParkingTicket`, `Payment`, their subclasses, and their custom exceptions contain the domain state and business rules.
- **View:** the four JavaFX tab classes display forms and tables and handle user actions.
- **Controller:** the four controller classes connect view actions to the `DataStore` and model objects.
- **Data storage:** `DataStore` holds the in-memory collections. `FileManager` reads and writes CSV files.
- **Observer:** `DataStore` notifies registered observers when vehicles, spots, tickets, or payments change, allowing the relevant tabs to refresh.

`Describable` is implemented by `Vehicle` and `ParkingSpot`.

## Requirement map (R1–R11)

The locations below refer to the source files in `src/`.

| Requirement | Implementation in this project |
|---|---|
| **R1 – Encapsulation** | Model state is stored in private fields. Constructors and setters validate input in `model/vehicle/Vehicle.java`, `Car.java`, `Motorcycle.java`, `model/parking/ParkingSpot.java`, `ReservedSpot.java`, `model/ticket/ParkingTicket.java`, and `model/payment/Payment.java` / `CardPayment.java`. |
| **R2 – Inheritance and abstraction** | `Vehicle` → `Car`, `Motorcycle`; `ParkingSpot` → `RegularSpot`, `ReservedSpot`; `ParkingTicket` → `HourlyTicket`, `DailyTicket`; `Payment` → `CashPayment`, `CardPayment`. Each subclass constructor calls `super(...)` and overrides the relevant abstract behavior. |
| **R3 – Polymorphism** | `datastore/DataStore.java`, `getExpectedRevenue()`: iterates over `ParkingTicket` objects and calls `ticket.calculateFee()`. `view/TicketTab.java`, `refresh()`: displays the returned expected-revenue value. |
| **R4 – Interface** | `model/Describable.java`; implemented by `model/vehicle/Vehicle.java` and `model/parking/ParkingSpot.java`. |
| **R5 – Collections and generics** | `datastore/DataStore.java`: typed `ArrayList` and `HashMap` collections for vehicles, parking spots, tickets, payments, and observers. |
| **R6 – Exceptions** | `VehicleException`, `ParkingSpotException`, `TicketException`, and `PaymentException` are defined in their respective model packages. Model/controller operations throw these exceptions; the JavaFX tabs catch errors and display `Alert` dialogs. |
| **R7 – File I/O** | `datastore/FileManager.java`: `loadAll()`, `saveAll()`, `loadVehicles()`, `saveVehicles()`, `loadParkingSpots()`, `saveParkingSpots()`, `loadTickets()`, `saveTickets()`, `loadPayments()`, and `savePayments()`. |
| **R8 – JavaFX GUI** | `Main.java`, `start()`: creates the `TabPane` and adds the four tabs. `view/VehicleTab.java`, `ParkingSpotTab.java`, `TicketTab.java`, and `PaymentTab.java` provide the module forms, tables, buttons, and lambda event handlers. |
| **R9 – MVC** | Domain classes are in `model/` and do not import JavaFX. JavaFX interface code is in `view/`; user actions are passed through `controller/`; shared data is held in `datastore/DataStore.java`. |
| **R10 – Singleton and Observer** | `datastore/DataStore.java`, `getInstance()`: provides the shared store. `DataStore` implements `observer/Subject.java`; tabs register `observer/DataObserver` callbacks through their controllers and refresh after relevant notifications. |
| **R11 – UML class diagram** | `UML/ParkingGarage_UML.png` documents the model classes, their attributes, operations, inheritance, interface implementation, and principal associations. |

**Course:** CMPE313 / ISYE313 — Object-Oriented Programming  
**Semester:** Fall 2026–2027  
**Team:** 25  
