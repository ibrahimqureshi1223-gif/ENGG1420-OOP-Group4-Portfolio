package ui;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

import modules.booking.Booking;
import modules.event.Event;
import modules.event.EventHandler;
import modules.user.User;
import modules.waitlist.Waitlist;

import java.util.ArrayList;

public class WaitlistUI extends VBox {

    // get them from the backend data
    private final EventHandler eventHandler;
    private final ArrayList<Booking> bookings;
    private final ArrayList<User> allUsers;
    private final ArrayList<Waitlist> waitlists;

    // javafx to store data as strings
    private final ObservableList<String[]> Rows;

    // user UI controls
    private ComboBox<Event> eventBox;
    private TableView<String[]> table;
    private Button cancelBtn;
    private Label statusLabel;
    private Button refreshBtn;


    // status constant, 0 -> approved
    private static final int WAITLISTED = 1;
    private static final int CANCELLED = 2;


    // Constructor
    public WaitlistUI(EventHandler eventHandler,
                      ArrayList<Booking> bookings,
                      ArrayList<User> allUsers,
                      ArrayList<Waitlist> allWaitlists) {

    this.eventHandler = eventHandler;
    this.allUsers = allUsers;
    this.waitlists = allWaitlists;
    this.bookings = bookings ;

    Rows = FXCollections.observableArrayList();

        buildUI();
        setupActions();
    }


    private void buildUI() {
        setSpacing(10);
        setPadding(new Insets(10));

        Label title = new Label("Waitlist Management");

        eventBox = new ComboBox<>(); // dropdown window to see eventbox
        eventBox.getItems().addAll(eventHandler.eventList);
        eventBox.setPromptText("Select an event");

        // table
        table = new TableView<>();
        table.setItems(Rows);
        table.setPrefHeight(300);



        // Columns (simple)
        TableColumn<String[], String> c0 = new TableColumn<>("Pos");
        c0.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[0]));

        TableColumn<String[], String> c1 = new TableColumn<>("Booking");
        c1.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[1]));

        TableColumn<String[], String> c2 = new TableColumn<>("User");
        c2.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[2]));

        TableColumn<String[], String> c3 = new TableColumn<>("Name");
        c3.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[3]));

        TableColumn<String[], String> c4 = new TableColumn<>("Time");
        c4.setCellValueFactory(d -> new javafx.beans.property.SimpleStringProperty(d.getValue()[4]));

        table.getColumns().addAll(c0, c1, c2, c3, c4);
        table.setPrefHeight(300);

        refreshBtn = new Button("Refresh");
        cancelBtn = new Button("Cancel Waitlisted Booking");

        statusLabel = new Label("");
        statusLabel.setStyle("-fx-text-fill: red;");

        getChildren().addAll(title, new Label("Pick Event:"), eventBox, refreshBtn, table, cancelBtn, statusLabel);

    }

    private void setupActions() {

        refreshBtn.setOnAction(n-> refresh());

        // cancel button, user must select a row if Not show error
        cancelBtn.setOnAction(n -> {
            Event x = eventBox.getValue();
            if (x == null) {
                System.out.println("No event selected");
                return;
            }
            if (!x.statusActive()) {
                System.out.println("No event selected");
                return;
            }

            String[] Row = table.getSelectionModel().getSelectedItem();
            if (Row == null) {
                System.out.println("Event cancelled");
                return;
            }

            String idBooking = Row[1];
            int res = cancelWaitlisted(idBooking);

            if (res == 1) {
                System.out.println("Success" + " "+"Cancelled waitlisted booking " + idBooking);
            } else if (res == 0) {
                System.out.println("Error" + " "+ "That booking is not waitlisted");
            } else {
                System.out.println("Error" + " "+ "Booking not found");
            }

            refresh();
        });
    }

        private void refresh() {

            Rows.clear();

            Event x = eventBox.getValue();
            if(x == null){
                statusLabel.setText("No event selected, pick an event");
                return;
            }

            if (!x.statusActive()) {
                statusLabel.setText("Event cancelled");
            }else  {
                statusLabel.setText("Event picked");
            }


            // get the waitlisted bookings
            ArrayList<Booking> list = new ArrayList<>();
            for (int i = 0; i < bookings.size(); i++) {
                Booking book = bookings.get(i);
                //since are getting string we cant use ==, use .equal
                if (book.getEventId().equals(x.getEventId()) && book.getBookingStatusInt() == WAITLISTED) {
                    list.add(book);
                }
            }

            // used bubble sort to sort the booking list
            for (int i = 0; i< list.size(); i++) {
                for (int j = 0 ; j< list.size() -1 ; j++) {
                    String s1 = list.get(j).getCreatedAt();
                    String s2 = list.get(j+1).getCreatedAt();
                    if (s1.compareTo(s2) > 0) {
                        Booking temp = list.get(j);
                        list.set(j, list.get(j+1));
                        list.set(j+1, temp);
                    }
                }
            }

            // check for duplicates: and remove
            for(int i = 0; i < list.size(); i++){
                for (int j = i +1; j < list.size(); j++){
                    //cmp for duplicates
                    if (list.get(i).getUserId().equals(list.get(j).getUserId())) {
                        list.remove(j);
                        j--;
                    }
                }
            }

            // show the rows
            for (int i = 0; i< list.size(); i++) {
                Booking book= list.get(i);
                Rows.add(new String[]{
                        "" + (i + 1),
                        book.getBookingId(),
                        book.getUserId(),
                        findName(book.getUserId()),
                        book.getCreatedAt()
                });
            }

            // show message if exsist
            showPromotion(x.getEventId());

        }
        private int cancelWaitlisted(String bookingId) {
        for (int i = 0; i < bookings.size();i++){
            Booking book = bookings.get(i);
            if (book.getBookingId().equals(bookingId)) {
                if(book.getBookingStatusInt() != WAITLISTED){
                    return 0;
                }
                book.setBookingStatus(CANCELLED);

                Waitlist m = findWaitlist(book.getEventId());
                if(m != null){
                    // remove only this specific booking from the waitlist queue
                    m.removeSpecificBooking(bookingId);
                }

                return 1;
            }

        }
        return -1;

    }

    private void showPromotion(String eventId) {
        Waitlist m = findWaitlist(eventId);
        if (m == null) {
            return;
        }
        String c = m.getLastPromotionMessage();
        if(c != null && c.length()>0){
            print("Promotion", c);
            m.clearLastPromotionMessage();
        }

    }

    private Waitlist findWaitlist(String eventId) {
        for (int i =0; i< waitlists.size(); i++) {
            Waitlist m = waitlists.get(i);
            if(m.getEvent().getEventId().equals(eventId)){
                return m;
            }
        }
        return null;
    }
    private String findName(String userId) {
        for (int i =0; i < allUsers.size(); i++){
            User user = allUsers.get(i);
            if (user.getUserId().equals(userId)){
                return user.getName();
            }
        }
        return "Unknown";
    }

    private void print(String title, String status){
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(status);
        alert.showAndWait();
    }

}
