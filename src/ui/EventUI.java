package ui;

import java.util.ArrayList;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import modules.event.Concert;
import modules.event.Event;
import modules.event.EventHandler;
import modules.event.Seminar;
import modules.event.Workshop;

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
        Button updateBtn = new Button("Update Selected");
        Button cancelBtn = new Button("Cancel Selected");

        // text field where the user types the event title to search for
        TextField searchField = new TextField();
        searchField.setPromptText("Search by title");

        // button that triggers the search when clicked
        Button searchBtn = new Button("Search");

        // dropdown to filter events by type (All, Workshop, Seminar, Concert)
        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("All", "Workshop", "Seminar", "Concert");
        filterBox.setValue("All"); // default to showing all events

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
        form.add(updateBtn, 1, 8);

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

        // group the search label, field, button, and filter dropdown together
        VBox searchSection = new VBox(10);
        searchSection.getChildren().addAll(
            new Label("Search / Filter Events"),
            searchField,
            searchBtn,
            filterBox
        );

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
            events.setAll(eventHandler.getAllEvents());

            eventIdField.clear();
            titleField.clear();
            dateTimeField.clear();
            locationField.clear();
            capacityField.clear();
            extraField.clear();
            eventTypeBox.setValue("Workshop");
            extraLabel.setText("Topic:");
        });

        updateBtn.setOnAction(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("No event selected", "Pick an event from the table first.");
                return;
            }

            String titleText = titleField.getText().trim();
            String dateTime = dateTimeField.getText().trim();
            String location = locationField.getText().trim();
            String capacityText = capacityField.getText().trim();

            if (titleText.isEmpty() || dateTime.isEmpty() || location.isEmpty() || capacityText.isEmpty()) {
                showInfo("Missing fields", "Fill in title, date/time, location, and capacity.");
                return;
            }

            int capacity;
            try {
                capacity = Integer.parseInt(capacityText);
            } catch (NumberFormatException ex) {
                showInfo("Invalid capacity", "Capacity must be a number.");
                return;
            }

            String eventType = eventTypeBox.getValue();
            String extraText = extraField.getText().trim();

            if (extraText.isEmpty()) {
                showInfo("Missing fields", "Fill in the extra field too.");
                return;
            }

            Event updatedEvent = createEventObject(
                selected.getEventId(),
                titleText,
                dateTime,
                location,
                capacity,
                selected.statusActive(),
                eventType,
                extraText
            );

            // /error trapping
            if (updatedEvent == null) {
                showInfo("Update failed", "Could not update the selected event.");
                return;
            }

            for (int i = 0; i < eventHandler.getAllEvents().size(); i++) {
                Event event = eventHandler.getAllEvents().get(i);
                if (event.getEventId().equals(selected.getEventId())) {
                    eventHandler.getAllEvents().set(i, updatedEvent);
                    break;
                }
            }

            events.setAll(eventHandler.getAllEvents());
            table.refresh();
            showInfo("Event updated", "Selected event was updated.");
        });

        // when search button is clicked, get matching events and refresh the table
        searchBtn.setOnAction(e -> {
            ArrayList<Event> results = eventHandler.searchEventsByTitle(searchField.getText());
            events.setAll(results); // update the table with search results
        });

        // when filter dropdown changes, filter events by the selected type and refresh table
        filterBox.setOnAction(e -> {
            ArrayList<Event> results = eventHandler.filterEventsByType(filterBox.getValue());
            events.setAll(results); // update the table with filtered results
        });

        cancelBtn.setOnAction(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                showInfo("No event selected", "Pick an event to cancel.");
                return;
            }
            eventHandler.eventHandlerCancel(selected.getEventId());
            table.refresh();
        });

        table.setOnMouseClicked(e -> {
            Event selected = table.getSelectionModel().getSelectedItem();
            if (selected == null) {
                return;
            }

            eventIdField.setText(selected.getEventId());
            titleField.setText(selected.getTitle());
            dateTimeField.setText(selected.getDateTime());
            locationField.setText(selected.getLocation());
            capacityField.setText(String.valueOf(selected.getCapacity()));

            if (selected.getEventType().equals("Workshop")) {
                eventTypeBox.setValue("Workshop");
                extraLabel.setText("Topic:");
                extraField.setText(((Workshop) selected).getTopic());
            } else if (selected.getEventType().equals("Seminar")) {
                eventTypeBox.setValue("Seminar");
                extraLabel.setText("Speaker Name:");
                extraField.setText(((Seminar) selected).getSpeakerName());
            } else if (selected.getEventType().equals("Concert")) {
                eventTypeBox.setValue("Concert");
                extraLabel.setText("Age Restriction:");
                extraField.setText(((Concert) selected).getAgeRestriction());
            }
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

    private Event createEventObject(String eventId, String title, String dateTime, String location,
                                    int capacity, boolean status, String eventType, String extraText) {
        if (eventType.equals("Workshop")) {
            return new Workshop(eventId, title, dateTime, location, capacity, status, extraText);
        } else if (eventType.equals("Seminar")) {
            return new Seminar(eventId, title, dateTime, location, capacity, status, extraText);
        } else if (eventType.equals("Concert")) {
            return new Concert(eventId, title, dateTime, location, capacity, status, extraText);
        }

        return null;
    }
}
