package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import modules.booking.Booking;
import modules.event.EventHandler;
import modules.user.*;

import java.util.ArrayList;

public class UserUI extends VBox {

    private final EventHandler eventHandler;
    private final ObservableList<User> users;

    public UserUI(EventHandler eventHandler) {
        this.eventHandler = eventHandler;
        this.users = FXCollections.observableArrayList(eventHandler.getAllUsers());

        setSpacing(12);
        setPadding(new Insets(15));

        Label title = new Label("User Management");
        title.setStyle("-fx-font-size: 18px; -fx-font-weight: bold;");

        // Form fields
        TextField userIdField = new TextField();
        TextField nameField = new TextField();
        TextField emailField = new TextField();
        ComboBox<String> userTypeCombo = new ComboBox<>();
        userTypeCombo.getItems().addAll("Student", "Staff", "Guest");
        userTypeCombo.setValue("Student");

        Button addBtn = new Button("Add User");
        Button viewDetailsBtn = new Button("View User Details");

        // Form layout
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));

        form.add(new Label("User ID:"), 0, 0);
        form.add(userIdField, 1, 0);
        form.add(new Label("Name:"), 0, 1);
        form.add(nameField, 1, 1);
        form.add(new Label("Email:"), 0, 2);
        form.add(emailField, 1, 2);
        form.add(new Label("Type:"), 0, 3);
        form.add(userTypeCombo, 1, 3);
        form.add(addBtn, 1, 4);

        // Table to display users
        TableView<User> table = new TableView<>(users);

        TableColumn<User, String> idCol = new TableColumn<>("User ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserId()));

        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        TableColumn<User, String> typeCol = new TableColumn<>("User Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserType()));

        table.getColumns().addAll(idCol, nameCol, emailCol, typeCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Add user action
        addBtn.setOnAction(e -> {
            String userId = userIdField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String userType = userTypeCombo.getValue();

            if (userId.isEmpty() || name.isEmpty() || email.isEmpty()) {
                showInfo("Missing fields", "Please fill in all fields.");
                return;
            }

            // Check if user already exists
            if (eventHandler.findUser(userId) != null) {
                showInfo("Duplicate ID", "User ID already exists.");
                return;
            }

            User user = null;
            if (userType.equals("Student")) {
                user = new Student(userId, name, email);
            } else if (userType.equals("Staff")) {
                user = new Staff(userId, name, email);
            } else if (userType.equals("Guest")) {
                user = new Guest(userId, name, email);
            }

            if (user != null && eventHandler.addUser(user)) {
                users.add(user);
                userIdField.clear();
                nameField.clear();
                emailField.clear();
                userTypeCombo.setValue("Student");
                showInfo("Success", "User added successfully!");
            } else {
                showInfo("Error", "Failed to add user.");
            }
        });

        // View user details action
        viewDetailsBtn.setOnAction(e -> {
            User selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("No user selected", "Please select a user from the table.");
                return;
            }

            // Show user details in a dialog
            TextArea detailsArea = new TextArea();
            detailsArea.setEditable(false);
            StringBuilder detailsText = new StringBuilder();
            detailsText.append(selected.getList()).append("\n\n");
            detailsText.append("Bookings:\n");

            ArrayList<Booking> bookings = eventHandler.getAllBookings();
            boolean foundBooking = false;

            for (int i = 0; i < bookings.size(); i++) {
                Booking booking = bookings.get(i);
                if (booking.getUserId().equals(selected.getUserId())) {
                    detailsText.append(booking.getList()).append("\n");
                    foundBooking = true;
                }
            }

            // /error trapping
            if (!foundBooking) {
                detailsText.append("No bookings found.");
            }

            detailsArea.setText(detailsText.toString());
            detailsArea.setPrefHeight(200);
            detailsArea.setPrefWidth(400);

            Dialog<Void> dialog = new Dialog<>();
            dialog.setTitle("User Details");
            dialog.getDialogPane().setContent(detailsArea);
            dialog.getDialogPane().getButtonTypes().add(ButtonType.CLOSE);
            dialog.showAndWait();
        });

        getChildren().addAll(title, form, table, viewDetailsBtn);
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
