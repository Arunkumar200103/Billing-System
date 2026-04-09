package com.billing.controller;

import com.billing.Main;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import java.io.IOException;

public class MainController {

    private static MainController instance;
    
    @FXML
    private StackPane contentArea;

    public void initialize() {
        instance = this;
        // Load default view (Dashboard)
        showDashboard();
    }

    public static MainController getInstance() {
        return instance;
    }

    public void setView(String fxmlPath) {
        try {
            FXMLLoader loader = new FXMLLoader(Main.class.getResource("ui/" + fxmlPath + ".fxml"));
            Parent view = loader.load();
            contentArea.getChildren().setAll(view);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void showDashboard() {
        setView("dashboard");
    }

    @FXML
    public void showNewInvoice() {
        setView("new_invoice");
    }

    @FXML
    public void showInvoicesReport() {
        setView("invoices_report");
    }

    @FXML
    public void showProductsReport() {
        setView("products_report");
    }

    @FXML
    public void showClientsReport() {
        setView("clients_report");
    }

    @FXML
    public void showSettings() {
        setView("edit_company_details");
    }
}
