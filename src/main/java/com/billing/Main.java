package com.billing;

import com.billing.db.DatabaseManager;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Main application entry point for the JavaFX Billing Software.
 */
public class Main extends Application {

    private static Scene scene;

    @Override
    public void start(Stage stage) throws IOException {
        // Initialize Database
        DatabaseManager.initializeDatabase();

        // Load Login Screen
        FXMLLoader loader = new FXMLLoader(Main.class.getResource("ui/login.fxml"));
        scene = new Scene(loader.load(), 800, 600);
        
        stage.setScene(scene);
        stage.setTitle("SHINE Billing Software - Login");
        stage.setResizable(false);
        stage.show();
    }

    public static void showMainLayout() {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("ui/main_layout.fxml"));
            Scene mainScene = new Scene(loader.load(), 1280, 720);
            Stage stage = (Stage) scene.getWindow();
            stage.setScene(mainScene);
            stage.setTitle("SHINE Billing Software - Dashboard");
            stage.setMaximized(true);
            stage.setResizable(true);
            scene = mainScene;
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void setView(String fxml) {
        com.billing.controller.MainController.getInstance().setView(fxml);
    }

    public static void main(String[] args) {
        launch();
    }
}
