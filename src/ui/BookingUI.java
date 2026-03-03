package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import modules.booking.Booking;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class BookingUI extends VBox {

    private static final int CONFIRMED = 0;
    private static final int CANCELLED = 2;

    private final ArrayList<Booking> bookings;
    private final ObservableList<Booking> tableBookings;

    public BookingUI(ArrayList<Booking> bookings) {
        this.bookings = bookings;
        this.tableBookings = FXCollections.observableArrayList(bookings);

        setSpacing(12);
        setPadding(new Insets(15));

        Label title = new Label("Booking Management");

        TextField bookingIdField = new TextField();
        TextField userIdField = new TextField();
        TextField eventIdField = new TextField();

        Button addBtn = new Button("Add Booking");
        Button cancelBtn = new Button("Cancel Selected");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Booking ID:"), 0, 0);
        form.add(bookingIdField, 1, 0);

        form.add(new Label("User ID:"), 0, 1);
        form.add(userIdField, 1, 1);

        form.add(new Label("Event ID:"), 0, 2);
        form.add(eventIdField, 1, 2);

        form.add(addBtn, 1, 3);

        TableView<Booking> table = new TableView<>(tableBookings);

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

        addBtn.setOnAction(e -> {
            String bookingId = bookingIdField.getText().trim();
            String userId = userIdField.getText().trim();
            String eventId = eventIdField.getText().trim();

            if (bookingId.isEmpty() || userId.isEmpty() || eventId.isEmpty()) {
                showInfo("Missing fields", "Fill in all fields.");
                return;
            }

            for (Booking b : bookings) {
                if (b.getBookingId().equalsIgnoreCase(bookingId)) {
                    showInfo("Duplicate ID", "Booking ID already exists.");
                    return;
                }
            }

            Booking booking = new Booking(bookingId, userId, eventId, LocalDateTime.now().toString(), CONFIRMED);
            bookings.add(booking);
            tableBookings.add(booking);

            bookingIdField.clear();
            userIdField.clear();
            eventIdField.clear();
        });

        cancelBtn.setOnAction(e -> {
            Booking selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("No booking selected", "Pick a booking to cancel.");
                return;
            }
            selected.setBookingStatus(CANCELLED);
            table.refresh();
        });

        getChildren().addAll(title, form, table, cancelBtn);
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
