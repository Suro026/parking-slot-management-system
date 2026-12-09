# ParkEase - Parking Slot Management System

Individual mini-project for **Object Oriented Programming & Java Lab (PCC-CS593)**, session 2026-27.

**Student:** Surajit Sadhukhan  **Roll No.:** 12130824021  **Group:** A

A desktop application in plain Java (Swing, no third-party libraries) that manages a parking lot:
slot map, vehicle check-in / check-out, automatic fee calculation, history, a revenue report and staff accounts.
The code is kept simple on purpose, and every file starts with a Hinglish comment explaining what it does and why.
This version implements 28 of the 44 requirements in the SRS (about 64 percent); the other 16 are listed there as future work.

For a full walkthrough (flow, CSV database, each Java file, OOP map, viva questions) open `docs/Project_Explained.html`.

## Requirements
* JDK 17 or newer (developed and tested on JDK 21)
* Windows, macOS or Linux with a desktop display

## Build and run
Windows: double-click `run.bat`.

Any platform:
```
javac -encoding UTF-8 -d out $(find src -name "*.java")
jar --create --file dist/ParkingSlotManagement.jar --main-class com.parking.Main -C out .
java -jar dist/ParkingSlotManagement.jar
```

## Sign-in (created on first run)
| Role          | Username    | Password    |
|---------------|-------------|-------------|
| Administrator | `admin`     | `admin123`  |
| Attendant     | `attendant` | `attend123` |

Passwords are stored only as salted SHA-256 hashes.

## Pages
| Page | What it does |
|------|--------------|
| Dashboard | Total / occupied / free bays, today's revenue, availability by vehicle type |
| Slot Map | Floor-wise coloured boxes (green free, red occupied); admin can add and delete bays |
| Check-In | Validated form, automatic bay choice, ticket popup |
| Check-Out | Search parked vehicles, fee, Cash / UPI / Card, receipt |
| History | All tickets with a search box |
| Reports | Total revenue, completed tickets, vehicles inside, average fee |
| Administration | Add and delete staff accounts (administrator only) |

Billing: 10 minutes free, then hourly round-up, daily cap of 10 hours, whole rupees. Rates per hour: Car 30, Bike 15, Truck 60.

## Data storage
Plain CSV files in a `data/` folder created on the first run: `slots.csv`, `tickets.csv`, `users.csv`.
Delete the folder to reset; demo data (12 bays, 6 old tickets, 2 users) is created again.

## Source layout (`src/com/parking`)
| Package | Contents |
|---------|----------|
| `model` | Vehicle (abstract), Car, Bike, Truck, VehicleFactory, VehicleType, ParkingSlot, Ticket, User (abstract), Admin, Attendant |
| `exception` | ParkingException and six subclasses |
| `util` | Validator, PasswordHasher, Format |
| `pricing` | PricingStrategy, AbstractPricing, StandardPricing |
| `storage` | Repository, CsvRepository, SlotRepository, TicketRepository, UserRepository |
| `service` | ParkingService, AuthService, ReportService, DemoData |
| `ui` | LoginFrame, MainFrame, BasePanel, seven page panels, TicketText |

OOP concepts: abstraction, inheritance, polymorphism (overriding and overloading), interfaces, generics, encapsulation,
custom checked exceptions, collections, and the Strategy, Template Method and Factory patterns.

## Tests
```
javac -encoding UTF-8 -cp out -d out-test test/Logic.java
java -cp "out;out-test" Logic
```
(use `:` instead of `;` on Linux/macOS). 20 cases, all pass; the same cases are in `docs/Test_Plan.xlsx`.

## Documents (`docs/`)
SRS.pdf, Database_Design.pdf, SPMP.pdf, Test_Plan.xlsx, Mini_Project_Report.pdf, Presentation.pdf,
Project_Explained.html, plus `uml/` (diagrams) and `screens/` (screenshots).

The earlier full-featured version (charts, themes, reservations, tariff settings) is kept in the Git tag `v1-full-version`.
