package ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import modules.event.Concert;
import modules.event.Event;
import modules.event.EventHandler;
import modules.event.Seminar;
import modules.event.Workshop;

import java.util.ArrayList;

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
        TextField extraField = new TextField();

        ComboBox<String> eventTypeBox = new ComboBox<>();
        eventTypeBox.getItems().addAll("Workshop", "Seminar", "Concert");
        eventTypeBox.setValue("Workshop");

        Label extraLabel = new Label("Topic:");

        Button addBtn = new Button("Add Event");
        Button cancelBtn = new Button("Cancel Selected");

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

        form.add(new Label("Event Type:"), 0, 5);
        form.add(eventTypeBox, 1, 5);

        form.add(extraLabel, 0, 6);
        form.add(extraField, 1, 6);

        form.add(addBtn, 1, 7);

        // simple search/filter controls
        TextField searchField = new TextField();
        searchField.setPromptText("Search title");

        ComboBox<String> typeBox = new ComboBox<>();
        typeBox.getItems().addAll("Workshop", "Seminar", "Concert");
        typeBox.setPromptText("Pick type");

        Button searchBtn = new Button("Search");
        Button filterBtn = new Button("Filter");
        Button showAllBtn = new Button("Show All");

        HBox searchBar = new HBox(10);
        searchBar.getChildren().addAll(searchField, searchBtn, typeBox, filterBtn, showAllBtn);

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

        TableColumn<Event, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getEventType()));

        table.getColumns().addAll(idCol, nameCol, dateCol, locCol, capCol, statusCol, typeCol);
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        eventTypeBox.setOnAction(e -> {
            String type = eventTypeBox.getValue();

            if (type.equals("Workshop")) {
                extraLabel.setText("Topic:");
            } else if (type.equals("Seminar")) {
                extraLabel.setText("Speaker Name:");
            } else {
                extraLabel.setText("Age Restriction:");
            }

            extraField.clear();
        });

        addBtn.setOnAction(e -> {
            String eventId = eventIdField.getText().trim();
            String titleText = titleField.getText().trim();
            String dateTime = dateTimeField.getText().trim();
            String location = locationField.getText().trim();
            String capacityText = capacityField.getText().trim();
            String eventType = eventTypeBox.getValue();
            String extraText = extraField.getText().trim();

            if (eventId.isEmpty() || titleText.isEmpty() || dateTime.isEmpty() || location.isEmpty() || capacityText.isEmpty() || extraText.isEmpty()) {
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

            Event newEvent = null;

            if (eventType.equals("Workshop")) {
                newEvent = new Workshop(eventId, titleText, dateTime, location, capacity, true, extraText);
            } else if (eventType.equals("Seminar")) {
                newEvent = new Seminar(eventId, titleText, dateTime, location, capacity, true, extraText);
            } else if (eventType.equals("Concert")) {
                newEvent = new Concert(eventId, titleText, dateTime, location, capacity, true, extraText);
            }

            // /error trapping
            if (newEvent == null) {
                showInfo("Error", "Could not create event.");
                return;
            }

            eventHandler.addEvent(newEvent);
            events.clear();
            events.addAll(eventHandler.getAllEvents());

            eventIdField.clear();
            titleField.clear();
            dateTimeField.clear();
            locationField.clear();
            capacityField.clear();
            extraField.clear();
            eventTypeBox.setValue("Workshop");
            extraLabel.setText("Topic:");
        });

        cancelBtn.setOnAction(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("No event selected", "Pick an event to cancel.");
                return;
            }

            selected.statusCancelled();
            table.refresh();
        });

        searchBtn.setOnAction(e -> {
            String text = searchField.getText().trim();
            ArrayList<Event> results = eventHandler.searchEventsByTitle(text);

            events.clear();
            events.addAll(results);
        });

        filterBtn.setOnAction(e -> {
            String type = typeBox.getValue();

            // /error trapping
            if (type == null) {
                showInfo("No type selected", "Pick an event type first.");
                return;
            }

            ArrayList<Event> results = eventHandler.filterEventsByType(type);

            events.clear();
            events.addAll(results);
        });

        showAllBtn.setOnAction(e -> {
            events.clear();
            events.addAll(eventHandler.getAllEvents());
            searchField.clear();
            typeBox.setValue(null);
        });

        getChildren().addAll(title, form, searchBar, table, cancelBtn);
    }

    private void showInfo(String title, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}
