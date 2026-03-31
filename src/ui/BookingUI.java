package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import modules.booking.Booking;
import modules.event.Event;
import modules.event.EventHandler;
import modules.user.User;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;

/*
 * BookingUI — Booking Management screen.
 *
 * This class handles three things:
 *   1. Add a booking for a user+event (enforces all booking rules inline)
 *   2. Cancel a selected booking (promotes waitlisted user if one exists)
 *   3. View all bookings for a specific user (dialog)
 *   4. View the confirmed + waitlist roster for a specific event (dialog)
 *
 * It takes an EventHandler so it can look up users, events, and the shared
 * booking list all in one place — the same pattern used by UserUI and EventUI.
 *
 * Booking status is stored as an int:  0 = Confirmed, 1 = Waitlisted, 2 = Cancelled
 */
public class BookingUI extends VBox {

    // Status constants — same values used in Booking.java
    private static final int CONFIRMED  = 0;
    private static final int WAITLISTED = 1;
    private static final int CANCELLED  = 2;

    // eventHandler gives us access to users, events, and the booking list
    private final EventHandler eventHandler;

    // bookings is the same list that EventHandler holds — changes here are
    // reflected everywhere else in the app automatically
    private final ArrayList<Booking> bookings;

    // tableBookings is the JavaFX-observable version of bookings so the
    // TableView refreshes when items are added
    private final ObservableList<Booking> tableBookings;

    public BookingUI(EventHandler eventHandler) {
        this.eventHandler = eventHandler;
        this.bookings     = eventHandler.getAllBookings();
        this.tableBookings = FXCollections.observableArrayList(bookings);

        setSpacing(12);
        setPadding(new Insets(15));

        // ----------------------------------------------------------------
        // Title
        // ----------------------------------------------------------------
        Label title = new Label("Booking Management");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // ----------------------------------------------------------------
        // Section 1 — Add Booking form
        // User fills in Booking ID, User ID, Event ID and clicks Add Booking.
        // All booking rules are checked before the booking is created.
        // ----------------------------------------------------------------
        Label addLabel = new Label("Add Booking");
        addLabel.setStyle("-fx-font-weight: bold;");

        TextField bookingIdField = new TextField();
        bookingIdField.setPromptText("e.g. B5001");

        TextField userIdField = new TextField();
        userIdField.setPromptText("e.g. U001");

        TextField eventIdField = new TextField();
        eventIdField.setPromptText("e.g. E301");

        Button addBtn    = new Button("Add Booking");
        Button cancelBtn = new Button("Cancel Selected");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.add(new Label("Booking ID:"), 0, 0);
        form.add(bookingIdField,           1, 0);
        form.add(new Label("User ID:"),    0, 1);
        form.add(userIdField,              1, 1);
        form.add(new Label("Event ID:"),   0, 2);
        form.add(eventIdField,             1, 2);
        form.add(addBtn,                   1, 3);

        // ----------------------------------------------------------------
        // Section 2 — Booking table (shows every booking in the system)
        // ----------------------------------------------------------------
        TableView<Booking> table = new TableView<>(tableBookings);
        table.setPrefHeight(180);

        TableColumn<Booking, String> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBookingId()));

        TableColumn<Booking, String> userCol = new TableColumn<>("User ID");
        userCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserId()));

        TableColumn<Booking, String> eventCol = new TableColumn<>("Event ID");
        eventCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEventId()));

        TableColumn<Booking, String> timeCol = new TableColumn<>("Created At");
        timeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getCreatedAt()));

        TableColumn<Booking, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getBookingStatus()));

        table.getColumns().addAll(idCol, userCol, eventCol, timeCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // ----------------------------------------------------------------
        // Section 3 — View User's Bookings
        // Enter a User ID and click View Bookings to see a dialog listing
        // every booking that user has, including event title and status.
        // ----------------------------------------------------------------
        Label viewUserLabel = new Label("View User's Bookings");
        viewUserLabel.setStyle("-fx-font-weight: bold;");

        TextField viewUserIdField = new TextField();
        viewUserIdField.setPromptText("Enter User ID (e.g. U001)");

        Button viewUserBtn = new Button("View Bookings");

        // ----------------------------------------------------------------
        // Section 4 — View Event Roster (Confirmed + Waitlist)
        // Pick an event from the dropdown and click View Roster to see a
        // dialog with two sections: confirmed attendees and the waitlist
        // in order (earliest booking time first).
        // ----------------------------------------------------------------
        Label rosterLabel = new Label("View Event Roster (Confirmed + Waitlist)");
        rosterLabel.setStyle("-fx-font-weight: bold;");

        // ComboBox shows all events — Event.toString() returns "E301 - Fall Welcome Concert"
        ComboBox<Event> rosterEventBox = new ComboBox<>();
        rosterEventBox.getItems().addAll(eventHandler.getAllEvents());
        rosterEventBox.setPromptText("Select an event");

        Button rosterBtn = new Button("View Roster");

        // ================================================================
        // ADD BOOKING — action
        // ================================================================
        addBtn.setOnAction(e -> {
            String bookingId = bookingIdField.getText().trim();
            String userId    = userIdField.getText().trim();
            String eventId   = eventIdField.getText().trim();

            // Rule: all fields must be filled
            if (bookingId.isEmpty() || userId.isEmpty() || eventId.isEmpty()) {
                showInfo("Missing fields", "Please fill in Booking ID, User ID, and Event ID.");
                return;
            }

            // Rule: booking ID must be unique
            for (Booking b : bookings) {
                if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                    showInfo("Duplicate ID", "A booking with ID " + bookingId + " already exists.");
                    return;
                }
            }

            // Rule: user must exist
            User user = eventHandler.findUser(userId);
            if (user == null) {
                showInfo("User not found", "No user found with ID: " + userId);
                return;
            }

            // Rule: event must exist
            Event event = eventHandler.findEvent(eventId);
            if (event == null) {
                showInfo("Event not found", "No event found with ID: " + eventId);
                return;
            }

            // Rule: event must be Active (not Cancelled)
            if (!event.statusActive()) {
                showInfo("Event cancelled", "You cannot book a cancelled event.");
                return;
            }

            // Rule: a user cannot book the same event twice (non-cancelled bookings only)
            for (Booking b : bookings) {
                if (b.getUserId().equals(userId)
                        && b.getEventId().equals(eventId)
                        && b.getBookingStatusInt() != CANCELLED) {
                    showInfo("Duplicate booking", user.getName() + " already has an active booking for this event.");
                    return;
                }
            }

            // Count how many confirmed bookings this user already has
            int confirmedCount = 0;
            for (Booking b : bookings) {
                if (b.getUserId().equals(userId) && b.getBookingStatusInt() == CONFIRMED) {
                    confirmedCount++;
                }
            }

            // Count how many confirmed seats are taken for this event (to check capacity)
            int eventConfirmedCount = 0;
            for (Booking b : bookings) {
                if (b.getEventId().equals(eventId) && b.getBookingStatusInt() == CONFIRMED) {
                    eventConfirmedCount++;
                }
            }

            // Decide whether the booking is Confirmed or Waitlisted
            int newStatus;
            if (eventConfirmedCount < event.getCapacity()) {
                // Event has room — check the user's confirmed booking limit first
                int maxAllowed = getMaxBookings(user);
                if (confirmedCount >= maxAllowed) {
                    showInfo("Booking limit reached",
                        user.getUserType() + " users can only have " + maxAllowed + " confirmed booking(s).\n"
                        + user.getName() + " already has " + confirmedCount + ".");
                    return;
                }
                newStatus = CONFIRMED;
            } else {
                // Event is full — place on waitlist (no limit check for waitlisted bookings)
                newStatus = WAITLISTED;
            }

            // Create the booking with the current date/time
            String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
            Booking newBooking = new Booking(bookingId, userId, eventId, createdAt, newStatus);

            // Add to the shared list AND to the observable list so the table updates
            bookings.add(newBooking);
            tableBookings.add(newBooking);

            String message = (newStatus == CONFIRMED)
                ? "Booking confirmed for " + user.getName() + "!"
                : "Event is full. " + user.getName() + " has been added to the waitlist.";
            showInfo("Booking created", message);

            bookingIdField.clear();
            userIdField.clear();
            eventIdField.clear();
        });

        // ================================================================
        // CANCEL BOOKING — action
        // Select a row in the table and click Cancel Selected.
        // If the booking was Confirmed, we promote the earliest Waitlisted
        // booking for the same event to Confirmed automatically.
        // ================================================================
        cancelBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("No booking selected", "Click a row in the table first, then click Cancel Selected.");
                return;
            }

            if (selected.getBookingStatusInt() == CANCELLED) {
                showInfo("Already cancelled", "This booking is already cancelled.");
                return;
            }

            boolean wasConfirmed = (selected.getBookingStatusInt() == CONFIRMED);
            selected.setBookingStatus(CANCELLED);

            // If the cancelled booking was Confirmed, promote the first person
            // on the waitlist (the one who booked earliest)
            if (wasConfirmed) {
                String eventId = selected.getEventId();

                // Find the earliest Waitlisted booking for this event
                Booking toPromote = null;
                for (Booking b : bookings) {
                    if (b.getEventId().equals(eventId) && b.getBookingStatusInt() == WAITLISTED) {
                        // createdAt is "yyyy-MM-dd'T'HH:mm" — string comparison works for ISO dates
                        if (toPromote == null || b.getCreatedAt().compareTo(toPromote.getCreatedAt()) < 0) {
                            toPromote = b;
                        }
                    }
                }

                if (toPromote != null) {
                    toPromote.setBookingStatus(CONFIRMED);
                    showInfo("Waitlist promotion",
                        "Booking " + toPromote.getBookingId()
                        + " (User: " + toPromote.getUserId() + ")"
                        + " has been promoted from Waitlisted to Confirmed.");
                }
            }

            table.refresh();
        });

        // ================================================================
        // VIEW USER'S BOOKINGS — action
        // Looks up every booking where userId matches, then shows them in
        // a dialog with the event title and booking status.
        // ================================================================
        viewUserBtn.setOnAction(e -> {
            String searchId = viewUserIdField.getText().trim();
            if (searchId.isEmpty()) {
                showInfo("Missing field", "Enter a User ID in the field above.");
                return;
            }

            // Make sure the user exists
            User user = eventHandler.findUser(searchId);
            if (user == null) {
                showInfo("User not found", "No user found with ID: " + searchId);
                return;
            }

            // Collect all bookings that belong to this user
            ArrayList<Booking> userBookings = new ArrayList<>();
            for (Booking b : bookings) {
                if (b.getUserId().equals(searchId)) {
                    userBookings.add(b);
                }
            }

            if (userBookings.isEmpty()) {
                showInfo("No bookings", user.getName() + " has no bookings in the system.");
                return;
            }

            // Build the text to display in the dialog
            StringBuilder sb = new StringBuilder();
            sb.append("User:  ").append(user.getName()).append("\n");
            sb.append("ID:    ").append(user.getUserId()).append("\n");
            sb.append("Type:  ").append(user.getUserType()).append("\n");
            sb.append("Email: ").append(user.getEmail()).append("\n\n");
            sb.append("--- Bookings (").append(userBookings.size()).append(") ---\n\n");

            for (Booking b : userBookings) {
                // Look up the event title so it is human-readable
                Event event = eventHandler.findEvent(b.getEventId());
                String eventTitle = (event != null) ? event.getTitle() : "(event not found)";

                sb.append("Booking: ").append(b.getBookingId()).append("\n");
                sb.append("  Event:  ").append(b.getEventId()).append(" - ").append(eventTitle).append("\n");
                sb.append("  Status: ").append(b.getBookingStatus()).append("\n");
                sb.append("  Date:   ").append(b.getCreatedAt()).append("\n\n");
            }

            showDialog("Bookings for " + user.getName(), sb.toString());
        });

        // ================================================================
        // VIEW EVENT ROSTER — action
        // Splits the event's bookings into two groups: Confirmed and
        // Waitlisted (sorted by createdAt, earliest first).
        // ================================================================
        rosterBtn.setOnAction(e -> {
            Event selectedEvent = rosterEventBox.getValue();
            if (selectedEvent == null) {
                showInfo("No event selected", "Pick an event from the dropdown.");
                return;
            }

            // Split bookings into Confirmed and Waitlisted for this event
            ArrayList<Booking> confirmedList  = new ArrayList<>();
            ArrayList<Booking> waitlistedList = new ArrayList<>();

            for (Booking b : bookings) {
                if (b.getEventId().equals(selectedEvent.getEventId())) {
                    if (b.getBookingStatusInt() == CONFIRMED) {
                        confirmedList.add(b);
                    } else if (b.getBookingStatusInt() == WAITLISTED) {
                        waitlistedList.add(b);
                    }
                }
            }

            // Sort the waitlist by createdAt so position 1 is the person who
            // booked earliest (bubble sort — same approach used in WaitlistUI)
            for (int i = 0; i < waitlistedList.size(); i++) {
                for (int j = 0; j < waitlistedList.size() - 1; j++) {
                    String t1 = waitlistedList.get(j).getCreatedAt();
                    String t2 = waitlistedList.get(j + 1).getCreatedAt();
                    if (t1.compareTo(t2) > 0) {
                        Booking temp = waitlistedList.get(j);
                        waitlistedList.set(j, waitlistedList.get(j + 1));
                        waitlistedList.set(j + 1, temp);
                    }
                }
            }

            // Build the roster text
            StringBuilder sb = new StringBuilder();
            sb.append("Event:    ").append(selectedEvent.getTitle()).append("\n");
            sb.append("ID:       ").append(selectedEvent.getEventId()).append("\n");
            sb.append("Status:   ").append(selectedEvent.getStatus()).append("\n");
            sb.append("Capacity: ").append(selectedEvent.getCapacity()).append("\n\n");

            // --- Confirmed section ---
            sb.append("=== CONFIRMED (").append(confirmedList.size())
              .append(" / ").append(selectedEvent.getCapacity()).append(") ===\n");
            if (confirmedList.isEmpty()) {
                sb.append("  No confirmed bookings.\n");
            } else {
                for (int i = 0; i < confirmedList.size(); i++) {
                    Booking b = confirmedList.get(i);
                    User u    = eventHandler.findUser(b.getUserId());
                    String userName = (u != null) ? u.getName() : "Unknown";
                    sb.append("  ").append(i + 1).append(". ")
                      .append(b.getUserId()).append(" - ").append(userName).append("\n");
                }
            }

            // --- Waitlist section ---
            sb.append("\n=== WAITLIST (").append(waitlistedList.size()).append(") ===\n");
            if (waitlistedList.isEmpty()) {
                sb.append("  No one on the waitlist.\n");
            } else {
                for (int i = 0; i < waitlistedList.size(); i++) {
                    Booking b = waitlistedList.get(i);
                    User u    = eventHandler.findUser(b.getUserId());
                    String userName = (u != null) ? u.getName() : "Unknown";
                    sb.append("  ").append(i + 1).append(". ")
                      .append(b.getUserId()).append(" - ").append(userName)
                      .append("  (booked: ").append(b.getCreatedAt()).append(")\n");
                }
            }

            showDialog("Roster: " + selectedEvent.getTitle(), sb.toString());
        });

        // ----------------------------------------------------------------
        // Assemble all sections into the VBox (top to bottom)
        // ----------------------------------------------------------------
        getChildren().addAll(
            title,
            new Separator(),
            addLabel,
            form,
            table,
            cancelBtn,
            new Separator(),
            viewUserLabel,
            viewUserIdField,
            viewUserBtn,
            new Separator(),
            rosterLabel,
            rosterEventBox,
            rosterBtn
        );
    }

    // ====================================================================
    // Helper: max confirmed bookings allowed per user type
    // (Student = 3, Staff = 5, Guest = 1)
    // ====================================================================
    private int getMaxBookings(User user) {
        if (user.getUserType().equals("Student")) return 3;
        if (user.getUserType().equals("Staff"))   return 5;
        return 1; // Guest
    }

    // ====================================================================
    // Helper: show a simple information popup
    // ====================================================================
    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // ====================================================================
    // Helper: show multi-line text in a scrollable dialog
    // Used for View User Bookings and View Event Roster
    // ====================================================================
    private void showDialog(String title, String content) {
        TextArea area = new TextArea(content);
        area.setEditable(false);
        area.setPrefHeight(350);
        area.setPrefWidth(450);

        Dialog<Void> dialog = new Dialog<>();
        dialog.setTitle(title);
        dialog.getDialogPane().setContent(area);
        dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
        dialog.showAndWait();
    }
}
