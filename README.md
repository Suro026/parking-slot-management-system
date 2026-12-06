# ParkEase - Parking Slot Management System

Individual mini-project for **Object Oriented Programming & Java Lab (PCC-CS593)**, session 2026-27.

**Student:** Surajit Sadhukhan  **Roll No.:** 12130824021  **Group:** A

A desktop application written in pure Java (Swing, no third-party libraries) that manages a multi-floor
parking lot: live slot map, vehicle check-in / check-out, automatic fee calculation, reservations,
history, reports and staff administration. The interface has a sidebar layout, a top-down drawing of
each floor on the dashboard, and a light / dark theme switch (login is always light).

## Requirements
* JDK 17 or newer (developed and tested on JDK 21)
* Windows, macOS or Linux with a desktop display

## Build and run
Windows: double-click `run.bat` (it builds the jar on first use).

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

Passwords are stored only as salted SHA-256 hashes. Change them from *Administration* after first login.

## Features
| Page | What it does |
|------|--------------|
| Dashboard | KPI cards, parking-lot drawing of every floor, occupancy donut, 7-day revenue chart, recent activity |
| Slot Map | Floor-by-floor tiles, filters; administrator can reserve, set maintenance, delete and add slots in bulk |
| Check-In | Validated form, auto or manual bay choice, ticket shown after issue |
| Check-Out | Search parked vehicles, live fee preview, cash / UPI / card, receipt |
| History | Search + filter every ticket, export to CSV |
| Reports | Revenue trend (7 / 14 / 30 days), arrivals by hour, revenue by vehicle type |
| Administration | Staff accounts and tariff settings (administrator only) |

Billing rules: free grace period, hourly rounding up, daily cap, weekend surcharge (all configurable).

## Data storage (file handling)
Everything is stored as plain files in the `data/` folder created next to the jar:

| File | Content |
|------|---------|
| `slots.csv` | id, floor, type, status, current plate, reserved-for |
| `tickets.csv` | every ticket: vehicle, owner, slot, entry / exit time, fee, payment |
| `users.csv` | username, salted password hash, name, role |
| `settings.properties` | hourly rates, grace period, daily cap, weekend surcharge |

Delete the `data/` folder to reset the system; demo data (42 bays and two weeks of history) is regenerated on next start.

## OOP concepts used (where to find them)
| Concept | Example |
|---------|---------|
| Abstraction / abstract classes | `Vehicle`, `User`, `AbstractPricing`, `CsvRepository` |
| Interfaces | `PricingStrategy`, `Repository<T>`, `AppContext`, `ParkingService.DataListener` |
| Inheritance (multilevel) | `Vehicle` -> `Car` -> `ElectricCar`; `StandardPricing` -> `WeekendPricing`; `User` -> `Admin` / `Attendant` |
| Polymorphism / overriding | `describe()`, `getWheels()`, `multiplier()`, `getName()`, `canAdminister()` |
| Overloading | `Vehicle` constructors, `ParkingService.findAvailableSlot(...)`, `Validator.number(...)` |
| Encapsulation | private fields + guarded state changes in `ParkingSlot`, `Ticket`, `Settings` |
| Exception handling | custom checked hierarchy under `ParkingException` (`ParkingFullException`, `InvalidInputException`, ...) |
| Collections / generics / streams | `List`, `Map`, `EnumMap`, `TreeSet`, `Optional`, `Repository<T>` |
| Design patterns | Strategy (pricing), Factory (`VehicleFactory`, `PricingFactory`), Observer (`DataListener`), Template Method |
| Packages / access modifiers | `model`, `service`, `storage`, `pricing`, `exception`, `util`, `ui` |
| File handling | `storage` package (CSV + properties, atomic writes) |
| GUI + validation | Java Swing with custom-painted components; regex input validation in `Validator` |

## Project layout
```
src/com/parking/
  Main.java
  model/       Vehicle, Car, Bike, Truck, ElectricCar, ParkingSlot, Ticket, User, Admin, Attendant, enums
  pricing/     PricingStrategy, AbstractPricing, StandardPricing, WeekendPricing, PricingFactory
  storage/     Repository, CsvRepository, Slot/Ticket/UserRepository
  service/     ParkingService, AuthService, ReportService, Settings, DemoData
  exception/   ParkingException and subclasses
  util/        Validator, Format, PasswordHasher
  ui/          LoginFrame, MainFrame, dialogs, theme, widgets/, panels/
```

## Documents (folder `docs/`)
| File | Content |
|------|---------|
| `SRS.pdf` | Software Requirements Specification (FR-01 to FR-44, NFR-01 to NFR-06) |
| `Database_Design.pdf` | File storage design and data dictionary |
| `SPMP.pdf` | Software Project Management Plan |
| `Test_Plan.xlsx` | 20 test cases linked to SRS requirement IDs |
| `Mini_Project_Report.pdf` | Mini-project report |
| `Presentation.pdf` | Presentation slides |
| `uml/` | Use case, class, sequence, activity, state, ER, DFD, V-model and architecture diagrams (PNG) |
| `screens/` | Screenshots used in the report |

## Tests
`test/Logic.java` calls the services directly (billing, validation, check-in/out, persistence); `test/T2.java` drives the login window and the History export.
Compile and run after building the jar:
```
javac -cp dist/ParkingSlotManagement.jar -d out-test test/Logic.java
java -cp "dist/ParkingSlotManagement.jar;out-test" Logic
```
(use `:` instead of `;` on Linux and macOS)

The runnable jar is `dist/ParkingSlotManagement.jar` (run with `java -jar`).
