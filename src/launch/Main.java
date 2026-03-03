package launch;

import javafx.scene.layout.VBox;
import javafx.application.Application;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.layout.BorderPane;
import javafx.stage.Stage;
import ui.UserUI;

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

        // Add the button into the VBox menu
        menu.getChildren().add(usersBtn);

        // Place the menu on the LEFT side of the BorderPane
        root.setLeft(menu);

        // Set the default page in the CENTER when the app first loads
        // This loads the UserUI screen automatically
        root.setCenter(new UserUI());

        // Navigation logic:
        // When the button is clicked, it reloads the UserUI screen
        // This is event-driven programming using a lambda expression
        usersBtn.setOnAction(e -> root.setCenter(new UserUI()));

        // Scene holds everything (root layout + size of window)
        Scene scene = new Scene(root, 900, 600);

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