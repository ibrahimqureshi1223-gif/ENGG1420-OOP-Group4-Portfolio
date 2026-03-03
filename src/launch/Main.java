package launch;

import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import modules.booking.Booking;
import modules.event.EventHandler;
import modules.user.User;
import modules.waitlist.Waitlist;
import ui.BookingUI;
import ui.EventUI;
import ui.UserUI;
import ui.WaitlistUI;

import java.util.ArrayList;

public class Main extends Application {

    @Override
    public void start(Stage stage) {
        // BorderPane is the main layout of the window
        // It lets us divide the screen into left, center, top, bottom, right
        BorderPane root = new BorderPane();

        // Create a vertical menu on the left side (menu-driven requirement)
        // VBox stacks components vertically
        VBox menu = new VBox(10); // 10 = spacing between elements

        // Create button that will open the User Management screen
        Button usersBtn = new Button("User Management");
        Button eventsBtn = new Button("Event Management");
        Button bookingsBtn = new Button("Booking Management");
        Button waitlistBtn = new Button("Waitlist Management");

        // Add the button into the VBox menu
        menu.getChildren().addAll(usersBtn, eventsBtn, bookingsBtn, waitlistBtn);

        // Place the menu on the LEFT side of the BorderPane
        root.setLeft(menu);

        // Shared in-memory data for basic UI screens
        EventHandler eventHandler = new EventHandler();
        ArrayList<Booking> bookings = new ArrayList<>();
        ArrayList<User> allUsers = new ArrayList<>();
        ArrayList<Waitlist> waitlists = new ArrayList<>();

        // Set the default page in the CENTER when the app first loads
        // This loads the UserUI screen automatically
        root.setCenter(new UserUI());

        // Navigation logic:
        // When the button is clicked, it reloads the UserUI screen
        // This is event-driven programming using a lambda expression
        usersBtn.setOnAction(e -> root.setCenter(new UserUI()));
        eventsBtn.setOnAction(e -> root.setCenter(new EventUI(eventHandler)));
        bookingsBtn.setOnAction(e -> root.setCenter(new BookingUI(bookings)));
        waitlistBtn.setOnAction(e -> root.setCenter(new WaitlistUI(eventHandler, bookings, allUsers, waitlists)));

        // Scene holds everything (root layout + size of window)
        Scene scene = new Scene(root, 900, 600);
        scene.getRoot().setStyle(
                "-fx-base: #1e1e1e; " +
                "-fx-background: #1e1e1e; " +
                "-fx-control-inner-background: #2b2b2b; " +
                "-fx-text-fill: #e6e6e6;"
        );

        // Set window title at the top
        stage.setTitle(" Phase 1 - Campus Event Booking");

        // Attach the scene to the stage (window)
        stage.setScene(scene);

        // Show the window on screen
        stage.show();
    }

    public static void main(String[] args) {
        // launch() starts the JavaFX application
        // It automatically calls the start() method above
        launch(args);
    }
}
