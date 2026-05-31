# Campus Event Booking System

A Java and JavaFX desktop application for managing campus events, users, bookings, and waitlists.

## Features

- Add users as Student, Staff, or Guest
- View user details and booking summary
- Add events as Workshop, Seminar, or Concert
- Search events by title
- Filter events by type
- Update event details
- Cancel events
- Create bookings
- Cancel bookings
- Automatic waitlist promotion
- View event roster
- View event waitlist
- Save and load data using CSV files

## Project Structure

- `src/`
  - `launch/` — contains the main file/class
  - `modules/` — contains backend classes
  - `ui/` — contains JavaFX UI classes
  - `data/` — contains saved CSV files
- `test/`
  - `tests/` — contains JUnit test files

## How to Run the Program

1. Open the project in IntelliJ IDEA.
2. Make sure JavaFX is added to the project libraries.
3. Open `src/launch/Main.java`.
4. Run `Main`.

The program loads data from:
- `data/users.csv`
- `data/events.csv`
- `data/bookings.csv`

When the program closes, it saves any changes to the data by overwriting the CSV files.

## How to Run the Tests

1. Open the project in IntelliJ IDEA.
2. Make sure JUnit 4 is added to the project.
3. Open `test/tests/BookingManagerTest.java`.
4. Right click the file and press `Run`.

## Main Classes

- `Main`
- `Booking`
- `BookingManager`
- `Event`
- `EventHandler`
- `Workshop`
- `Seminar`
- `Concert`
- `FileManager`
- `User`
- `Student`
- `Staff`
- `Guest`
- `Waitlist`
- `BookingUi`
- `EventUi`
- `UserUi`
- `WaitlistUi`

## Notes

- Booking IDs are generated automatically by the system.
- Event statuses are `Active` and `Cancelled`.
- Booking statuses are `Confirmed`, `Waitlisted`, and `Cancelled`.

## Course

ENGG*1420 Object-Oriented Programming - Winter 2026
