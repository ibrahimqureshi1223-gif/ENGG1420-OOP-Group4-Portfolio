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
        BorderPane root = new BorderPane();

        // Left-side menu (menu-driven requirement)
        VBox menu = new VBox(10);
        Button usersBtn = new Button("User Management");
        menu.getChildren().add(usersBtn);

        root.setLeft(menu);

        // Default page (2.1)
        root.setCenter(new UserUI());

        // Navigation
        usersBtn.setOnAction(e -> root.setCenter(new UserUI()));

        Scene scene = new Scene(root, 900, 600);
        stage.setTitle(" Phase 1 - Campus Event Booking");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
