package com.billing;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.stage.Stage;
import java.io.PrintWriter;

public class TestFxml extends Application {
    @Override
    public void start(Stage primaryStage) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/billing/ui/add_product.fxml"));
            Parent root = loader.load();
            System.out.println("SUCCESSFULLY LOADED FXML");
        } catch (Exception e) {
            try (PrintWriter pw = new PrintWriter("exception.txt")) {
                e.printStackTrace(pw);
            } catch (Exception writingException) {
            }
            System.exit(1);
        }
        System.exit(0);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
