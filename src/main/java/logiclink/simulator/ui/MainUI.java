package logiclink.simulator.ui;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.stage.Stage;

public class MainUI extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        Parent root = FXMLLoader.load(getClass().getResource("/hello-view.fxml"));

        // Make sure your original PNG is in src/main/resources/assets/icon.png
        try {
            Image icon = new Image(getClass().getResourceAsStream("/assets/AND.png")); // Use any png for test or your icon.png
            stage.getIcons().add(icon);
        } catch (Exception e) {
            System.out.println("Window icon not found.");
        }
        // --------------------

        stage.setTitle("LogicLink");
        stage.setScene(new Scene(root, 1000, 700));
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}