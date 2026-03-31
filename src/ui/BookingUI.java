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

public class BookingUI extends VBox {

    // booking status codes, same as in Booking.java
    private static final int CONFIRMED  = 0;
    private static final int WAITLISTED = 1;
    private static final int CANCELLED  = 2;

    private final EventHandler eventHandler;
    private final ArrayList<Booking> bookings;
    private final ObservableList<Booking> tableBookings;

    public BookingUI(EventHandler eventHandler) {
        this.eventHandler  = eventHandler;
        this.bookings      = eventHandler.getAllBookings(); // shared list, same one used everywhere
        this.tableBookings = FXCollections.observableArrayList(bookings);

        setSpacing(12);
        setPadding(new Insets(15));

        Label title = new Label("Booking Management");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // form fields for adding a booking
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

        // table showing all bookings in the system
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

        // view user bookings section
        Label viewUserLabel = new Label("View User's Bookings");
        viewUserLabel.setStyle("-fx-font-weight: bold;");

        TextField viewUserIdField = new TextField();
        viewUserIdField.setPromptText("Enter User ID (e.g. U001)");

        Button viewUserBtn = new Button("View Bookings");

        // view event roster section
        Label rosterLabel = new Label("View Event Roster (Confirmed + Waitlist)");
        rosterLabel.setStyle("-fx-font-weight: bold;");

        // dropdown shows all events, Event.toString() gives us "E301 - Fall Welcome Concert"
        ComboBox<Event> rosterEventBox = new ComboBox<>();
        rosterEventBox.getItems().addAll(eventHandler.getAllEvents());
        rosterEventBox.setPromptText("Select an event");

        Button rosterBtn = new Button("View Roster");

        // add booking button logic
        addBtn.setOnAction(e -> {
            String bookingId = bookingIdField.getText().trim();
            String userId    = userIdField.getText().trim();
            String eventId   = eventIdField.getText().trim();

            // all fields must be filled
            if (bookingId.isEmpty() || userId.isEmpty() || eventId.isEmpty()) {
                showInfo("Missing fields", "Please fill in Booking ID, User ID, and Event ID.");
                return;
            }

            // booking ID must not already exist
            for (Booking b : bookings) {
                if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                    showInfo("Duplicate ID", "A booking with ID " + bookingId + " already exists.");
                    return;
                }
            }

            // user must exist in the system
            User user = eventHandler.findUser(userId);
            if (user == null) {
                showInfo("User not found", "No user found with ID: " + userId);
                return;
            }

            // event must exist in the system
            Event event = eventHandler.findEvent(eventId);
            if (event == null) {
                showInfo("Event not found", "No event found with ID: " + eventId);
                return;
            }

            // cannot book a cancelled event
            if (!event.statusActive()) {
                showInfo("Event cancelled", "You cannot book a cancelled event.");
                return;
            }

            // same user cannot book the same event twice (ignore their cancelled bookings)
            for (Booking b : bookings) {
                if (b.getUserId().equals(userId)
                        && b.getEventId().equals(eventId)
                        && b.getBookingStatusInt() != CANCELLED) {
                    showInfo("Duplicate booking", user.getName() + " already has an active booking for this event.");
                    return;
                }
            }

            // count how many confirmed bookings this user already has
            int confirmedCount = 0;
            for (Booking b : bookings) {
                if (b.getUserId().equals(userId) && b.getBookingStatusInt() == CONFIRMED) {
                    confirmedCount++;
                }
            }

            // count confirmed seats already taken for this event
            int eventConfirmedCount = 0;
            for (Booking b : bookings) {
                if (b.getEventId().equals(eventId) && b.getBookingStatusInt() == CONFIRMED) {
                    eventConfirmedCount++;
                }
            }

            // decide if the booking is confirmed or goes to waitlist
            int newStatus;
            if (eventConfirmedCount < event.getCapacity()) {
                // event has room, but check if user has hit their booking limit
                int maxAllowed = getMaxBookings(user);
                if (confirmedCount >= maxAllowed) {
                    showInfo("Booking limit reached",
                        user.getUserType() + " users can only have " + maxAllowed + " confirmed booking(s).\n"
                        + user.getName() + " already has " + confirmedCount + ".");
                    return;
                }
                newStatus = CONFIRMED;
            } else {
                // event is full, put them on the waitlist
                newStatus = WAITLISTED;
            }

            String createdAt = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm"));
            Booking newBooking = new Booking(bookingId, userId, eventId, createdAt, newStatus);

            // add to both lists so the table refreshes immediately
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

        // cancel booking button logic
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

            // if the cancelled booking was confirmed, promote the earliest waitlisted person
            if (wasConfirmed) {
                String eventId = selected.getEventId();

                // find the waitlisted booking with the earliest createdAt timestamp
                Booking toPromote = null;
                for (Booking b : bookings) {
                    if (b.getEventId().equals(eventId) && b.getBookingStatusInt() == WAITLISTED) {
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

        // view user bookings button logic
        viewUserBtn.setOnAction(e -> {
            String searchId = viewUserIdField.getText().trim();
            if (searchId.isEmpty()) {
                showInfo("Missing field", "Enter a User ID in the field above.");
                return;
            }

            User user = eventHandler.findUser(searchId);
            if (user == null) {
                showInfo("User not found", "No user found with ID: " + searchId);
                return;
            }

            // collect all bookings for this user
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

            // build the text shown in the dialog
            StringBuilder sb = new StringBuilder();
            sb.append("User:  ").append(user.getName()).append("\n");
            sb.append("ID:    ").append(user.getUserId()).append("\n");
            sb.append("Type:  ").append(user.getUserType()).append("\n");
            sb.append("Email: ").append(user.getEmail()).append("\n\n");
            sb.append("Bookings (").append(userBookings.size()).append(")\n\n");

            for (Booking b : userBookings) {
                Event event = eventHandler.findEvent(b.getEventId());
                String eventTitle = (event != null) ? event.getTitle() : "(event not found)";

                sb.append("Booking: ").append(b.getBookingId()).append("\n");
                sb.append("  Event:  ").append(b.getEventId()).append(" - ").append(eventTitle).append("\n");
                sb.append("  Status: ").append(b.getBookingStatus()).append("\n");
                sb.append("  Date:   ").append(b.getCreatedAt()).append("\n\n");
            }

            showDialog("Bookings for " + user.getName(), sb.toString());
        });

        // view event roster button logic
        rosterBtn.setOnAction(e -> {
            Event selectedEvent = rosterEventBox.getValue();
            if (selectedEvent == null) {
                showInfo("No event selected", "Pick an event from the dropdown.");
                return;
            }

            // split bookings for this event into confirmed and waitlisted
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

            // sort waitlist by booking time, earliest first (same bubble sort used in WaitlistUI)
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

            StringBuilder sb = new StringBuilder();
            sb.append("Event:    ").append(selectedEvent.getTitle()).append("\n");
            sb.append("ID:       ").append(selectedEvent.getEventId()).append("\n");
            sb.append("Status:   ").append(selectedEvent.getStatus()).append("\n");
            sb.append("Capacity: ").append(selectedEvent.getCapacity()).append("\n\n");

            // confirmed attendees
            sb.append("CONFIRMED (").append(confirmedList.size())
              .append(" / ").append(selectedEvent.getCapacity()).append(")\n");
            if (confirmedList.isEmpty()) {
                sb.append("  No confirmed bookings.\n");
            } else {
                for (int i = 0; i < confirmedList.size(); i++) {
                    Booking b   = confirmedList.get(i);
                    User u      = eventHandler.findUser(b.getUserId());
                    String name = (u != null) ? u.getName() : "Unknown";
                    sb.append("  ").append(i + 1).append(". ")
                      .append(b.getUserId()).append(" - ").append(name).append("\n");
                }
            }

            // waitlist in order
            sb.append("\nWAITLIST (").append(waitlistedList.size()).append(")\n");
            if (waitlistedList.isEmpty()) {
                sb.append("  No one on the waitlist.\n");
            } else {
                for (int i = 0; i < waitlistedList.size(); i++) {
                    Booking b   = waitlistedList.get(i);
                    User u      = eventHandler.findUser(b.getUserId());
                    String name = (u != null) ? u.getName() : "Unknown";
                    sb.append("  ").append(i + 1).append(". ")
                      .append(b.getUserId()).append(" - ").append(name)
                      .append("  (booked: ").append(b.getCreatedAt()).append(")\n");
                }
            }

            showDialog("Roster: " + selectedEvent.getTitle(), sb.toString());
        });

        // add everything to the screen top to bottom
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

    // returns how many confirmed bookings a user type is allowed to have
    private int getMaxBookings(User user) {
        if (user.getUserType().equals("Student")) return 3;
        if (user.getUserType().equals("Staff"))   return 5;
        return 1; // Guest
    }

    // simple popup with a title and message
    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    // popup with a scrollable text area, used for the user bookings and roster views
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
