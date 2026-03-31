package ui;

import java.util.ArrayList;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import modules.event.Event;
import modules.event.EventHandler;

public class EventUI extends VBox {

    private final EventHandler eventHandler;
    private final ObservableList<Event> events;

    public EventUI(EventHandler eventHandler) {
        this.eventHandler = eventHandler;
        this.events = FXCollections.observableArrayList(eventHandler.eventList);

        setSpacing(12);
        setPadding(new Insets(15));

        Label title = new Label("Event Management");

        TextField eventIdField = new TextField();
        TextField titleField = new TextField();
        TextField dateTimeField = new TextField();
        TextField locationField = new TextField();
        TextField capacityField = new TextField();

        Button addBtn = new Button("Add Event");
        Button cancelBtn = new Button("Cancel Selected");

        TextField searchField = new TextField();
        searchField.setPromptText("Search by title");

        Button searchBtn = new Button("Search");

        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All", "Workshop", "Seminar", "Concert");
        filterBox.setValue("All");

        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Event ID:"), 0, 0);
        form.add(eventIdField, 1, 0);

        form.add(new Label("Title:"), 0, 1);
        form.add(titleField, 1, 1);

        form.add(new Label("Date/Time:"), 0, 2);
        form.add(dateTimeField, 1, 2);

        form.add(new Label("Location:"), 0, 3);
        form.add(locationField, 1, 3);

        form.add(new Label("Capacity:"), 0, 4);
        form.add(capacityField, 1, 4);

        form.add(addBtn, 1, 5);

        TableView<Event> table = new TableView<>(events);

        TableColumn<Event, String> idCol = new TableColumn<>("Event ID");
        idCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEventId()));

        TableColumn<Event, String> nameCol = new TableColumn<>("Title");
        nameCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTitle()));

        TableColumn<Event, String> dateCol = new TableColumn<>("Date/Time");
        dateCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDateTime()));

        TableColumn<Event, String> locCol = new TableColumn<>("Location");
        locCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getLocation()));

        TableColumn<Event, String> capCol = new TableColumn<>("Capacity");
        capCol.setCellValueFactory(d -> new SimpleStringProperty(String.valueOf(d.getValue().getCapacity())));

        TableColumn<Event, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().statusActive() ? "Active" : "Cancelled"));

        table.getColumns().addAll(idCol, nameCol, dateCol, locCol, capCol, statusCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        VBox searchSection = new VBox(10);
        searchSection.getChildren().addAll(
            new Label("Search / Filter Events"),
            searchField,
            searchBtn,
            filterBox
        );

        addBtn.setOnAction(e -> {
            String eventId = eventIdField.getText().trim();
            String titleText = titleField.getText().trim();
            String dateTime = dateTimeField.getText().trim();
            String location = locationField.getText().trim();
            String capacityText = capacityField.getText().trim();

            if (eventId.isEmpty() || titleText.isEmpty() || dateTime.isEmpty() || location.isEmpty() || capacityText.isEmpty()) {
                showInfo("Missing fields", "Fill in all fields.");
                return;
            }

            int capacity;
            try {
                capacity = Integer.parseInt(capacityText);
            } catch (NumberFormatException ex) {
                showInfo("Invalid capacity", "Capacity must be a number.");
                return;
            }

            if (eventHandler.findEvent(eventId) != null) {
                showInfo("Duplicate ID", "Event ID already exists.");
                return;
            }

            Event newEvent = new Event(eventId, titleText, dateTime, location, capacity, true);
            eventHandler.addEvent(newEvent);
            events.add(newEvent);

            eventIdField.clear();
            titleField.clear();
            dateTimeField.clear();
            locationField.clear();
            capacityField.clear();
        });

        searchBtn.setOnAction(e -> {
            ArrayList<Event> results = eventHandler.searchEventsByTitle(searchField.getText());
            events.setAll(results);
        });

        filterBox.setOnAction(e -> {
            ArrayList<Event> results = eventHandler.filterEventsByType(filterBox.getValue());
            events.setAll(results);
        });

        cancelBtn.setOnAction(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("No event selected", "Pick an event to cancel.");
                return;
            }
            // use eventHandler to cancel so waitlist gets cleared too -> changes made by mohamed sammour
            eventHandler.eventHandlerCancel(selected.getEventId());
            table.refresh();
        });

        getChildren().addAll(title, form, searchSection, table, cancelBtn);
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
