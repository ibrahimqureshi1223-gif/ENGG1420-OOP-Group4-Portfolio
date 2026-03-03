package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import modules.user.*;

public class UserUI extends VBox {

    private final ObservableList<User> users = FXCollections.observableArrayList();

    public UserUI() {
        setSpacing(12);
        setPadding(new Insets(15));

        Label title = new Label("User Management (2.1)");

        // Inputs
        TextField userIdField = new TextField();
        TextField nameField = new TextField();
        TextField emailField = new TextField();

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Student", "Staff", "Guest");
        typeBox.getSelectionModel().selectFirst();
        //i need this

        Button addBtn = new Button("Add User");

        // Form layout
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("User ID:"), 0, 0);
        form.add(userIdField, 1, 0);

        form.add(new Label("Name:"), 0, 1);
        form.add(nameField, 1, 1);

        form.add(new Label("Email:"), 0, 2);
        form.add(emailField, 1, 2);

        form.add(new Label("Type:"), 0, 3);
        form.add(typeBox, 1, 3);

        form.add(addBtn, 1, 4);

        // Table
        TableView<User> table = new TableView<>(users);

        TableColumn<User, String> idCol = new TableColumn<>("User ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserId()));

        TableColumn<User, String> nameCol = new TableColumn<>("Name");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getName()));

        TableColumn<User, String> emailCol = new TableColumn<>("Email");
        emailCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEmail()));

        TableColumn<User, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getUserType()));

        table.getColumns().addAll(idCol, nameCol, emailCol, typeCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        // Details
        Label details = new Label("Select a user to view details.");
        table.getSelectionModel().selectedItemProperty().addListener((obs, oldU, newU) -> {
            if (newU != null) details.setText(newU.getList());
        });

        // Add button logic
        addBtn.setOnAction(e -> {
            String userId = userIdField.getText().trim();
            String name = nameField.getText().trim();
            String email = emailField.getText().trim();
            String type = typeBox.getValue();

            if (userId.isEmpty() || name.isEmpty() || email.isEmpty()) {
                showInfo("Missing fields", "Please fill userId, name, and email.");
                return;
            }

            for (User u : users) {
                if (u.getUserId().equalsIgnoreCase(userId)) {
                    showInfo("Duplicate User ID", "That userId already exists.");
                    return;
                }
            }

            User newUser;
            switch (type) {
                case "Student" -> newUser = new Student(userId, name, email);
                case "Staff" -> newUser = new Staff(userId, name, email);
                default -> newUser = new Guest(userId, name, email);
            }

            users.add(newUser);

            userIdField.clear();
            nameField.clear();
            emailField.clear();
            typeBox.getSelectionModel().selectFirst();
        });

        getChildren().addAll(title, form, table, new Separator(), details);
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
