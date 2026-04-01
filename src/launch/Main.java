package launch;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modules.booking.Booking;
import modules.booking.BookingManager;
import modules.event.EventHandler;
import modules.file.FileManager;
import modules.user.User;
import modules.waitlist.Waitlist;
import ui.BookingUI;
import ui.EventUI;
import ui.UserUI;
import ui.WaitlistUI;

import java.util.ArrayList;

public class Main extends Application {

    private EventHandler eventHandler;

    @Override
    public void start(Stage stage) {
        // Initialize EventHandler
        eventHandler = new EventHandler();

        // Load existing data from files
        FileManager.loadAll(eventHandler);

        // Create BookingManager to manage bookings and waitlists
        BookingManager bookingManager = new BookingManager(eventHandler.getAllUsers(), eventHandler);

        // Connect waitlists between BookingManager and EventHandler
        // so EventHandler can clear waitlists when events are cancelled
        eventHandler.setWaitlists(bookingManager.getWaitlists());

        // Print summary of loaded data
        System.out.println("=== System Loaded ===");
        System.out.println("Users: " + eventHandler.getAllUsers().size());
        System.out.println("Events: " + eventHandler.getAllEvents().size());
        System.out.println("Bookings: " + eventHandler.getAllBookings().size());
        System.out.println("====================");

        // BorderPane is the main layout
        BorderPane root = new BorderPane();

        // Create menu
        VBox menu = new VBox(10);
        Button usersBtn = new Button("User Management");
        Button eventsBtn = new Button("Event Management");
        Button bookingsBtn = new Button("Booking Management");
        Button waitlistBtn = new Button("Waitlist Management");

        menu.getChildren().addAll(usersBtn, eventsBtn, bookingsBtn, waitlistBtn);
        root.setLeft(menu);

        // Create ArrayLists for UI compatibility
        ArrayList<Booking> bookings = eventHandler.getAllBookings();
        ArrayList<User> allUsers = eventHandler.getAllUsers();
        ArrayList<Waitlist> waitlists = bookingManager.getWaitlists();

        // Set the default page - PASS eventHandler to UserUI
        root.setCenter(new UserUI(eventHandler));

        // Navigation logic - PASS eventHandler to UserUI
        usersBtn.setOnAction(e -> root.setCenter(new UserUI(eventHandler)));
        eventsBtn.setOnAction(e -> root.setCenter(new EventUI(eventHandler)));
        bookingsBtn.setOnAction(e -> root.setCenter(new BookingUI(eventHandler, bookingManager)));
        waitlistBtn.setOnAction(e -> root.setCenter(new WaitlistUI(eventHandler, bookings, allUsers, waitlists)));

        // Scene setup
        Scene scene = new Scene(root, 900, 600);
        scene.getRoot().setStyle(
                "-fx-base: #1e1e1e; " +
                        "-fx-background: #1e1e1e; " +
                        "-fx-control-inner-background: #2b2b2b; " +
                        "-fx-text-fill: #e6e6e6;"
        );

        stage.setTitle("Campus Event Booking System");
        stage.setScene(scene);
        stage.show();

        // Save data when window is closed
        stage.setOnCloseRequest(e -> {
            System.out.println("\nSaving data before exit...");
            FileManager.saveAll(eventHandler);
            System.out.println("Goodbye!");
            Platform.exit();
        });
    }

    public static void main(String[] args) {
        launch(args);
    }
}
