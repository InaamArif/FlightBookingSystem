# Flight Booking System

A Java desktop application for managing flights, customers, and bookings — built with both a command-line interface and a Swing GUI.

## Features

- Add, list, and view flights and customers
- Add, edit, and cancel bookings
- Command design pattern: each user action (`addflight`, `addbooking`, `cancelbooking`, etc.) is implemented as its own `Command`, decoupling the parser from business logic
- File-based persistence — flights, customers, and bookings are loaded from and saved to text files on start/exit
- Custom exception handling via `FlightBookingSystemException`
- JUnit test suite covering core domain logic (`Flight`, `Customer`, `DataStorage`)
- Optional Swing GUI (`loadgui` command) for a visual view of flights, customers, and bookings

## Tech Stack

Java · Swing · JUnit

## Project Structure

```
src/bcu/cmp5332/bookingsystem/
├── commands/     # One class per user command (Command design pattern)
├── data/         # File I/O and persistence
├── gui/          # Swing GUI windows
├── main/         # Entry point, command parser, custom exceptions
├── model/        # Core domain classes: Flight, Customer, Booking, FlightBookingSystem
└── Test/         # JUnit tests
```

## Running It

This is an Eclipse-style Java project (no Maven/Gradle wrapper). To run it:

1. Import the `src` folder into your IDE of choice (Eclipse, IntelliJ) as a Java project.
2. Add JUnit 4 to the build path if you want to run the tests in `Test/`.
3. Run `bcu.cmp5332.bookingsystem.main.Main` — this launches the command-line interface.
4. From the CLI, type `help` to see all available commands, or `loadgui` to open the Swing GUI.

## Sample Commands

```
listflights
listcustomers
addflight
addcustomer
showflight 1
addbooking 1 1
cancelbooking 1 1
loadgui
help
exit
```

## Background

Built as an individual project for the Software Design module of my BSc (Hons) Computer Science at Birmingham City University.
