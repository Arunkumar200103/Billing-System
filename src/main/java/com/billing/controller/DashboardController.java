package com.billing.controller;

import com.billing.Main;
import com.billing.db.DatabaseManager;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import java.sql.*;

public class DashboardController {

    @FXML private Label unpaidInvoicesCount;
    @FXML private Label overdueQuotesCount;
    @FXML private Label lowStockCount;
    @FXML private Label unpaidBillsCount;
    @FXML private Label totalSalesLabel;

    @FXML
    public void initialize() {
        refreshDashboardStats();
    }

    private void refreshDashboardStats() {
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Unpaid Invoices
            ResultSet rsInvoices = stmt.executeQuery("SELECT COUNT(*) FROM invoices WHERE status = 'Unpaid'");
            if (rsInvoices.next()) unpaidInvoicesCount.setText(String.valueOf(rsInvoices.getInt(1)));
            
            // Low Stock Items (Stock < 10)
            ResultSet rsStock = stmt.executeQuery("SELECT COUNT(*) FROM products WHERE stock < 10");
            if (rsStock.next()) lowStockCount.setText(String.valueOf(rsStock.getInt(1)));
            
            // Overdue Quotes
            ResultSet rsQuotes = stmt.executeQuery("SELECT COUNT(*) FROM quotations");
            if (rsQuotes.next()) overdueQuotesCount.setText(String.valueOf(rsQuotes.getInt(1)));

            // Total Sales Today
            String today = java.time.LocalDate.now().toString();
            ResultSet rsSales = stmt.executeQuery("SELECT SUM(total_amount) FROM invoices WHERE date = '" + today + "'");
            if (rsSales.next()) {
                double totalSales = rsSales.getDouble(1);
                totalSalesLabel.setText("₹ " + String.format("%.2f", totalSales));
            }
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleNewInvoice() {
        Main.setView("new_invoice");
    }

    @FXML
    public void handleInvoicesReport() {
        Main.setView("invoices_report");
    }

    @FXML
    public void handleProductsReport() {
        Main.setView("products_report");
    }

    @FXML
    public void handleClientsReport() {
        Main.setView("clients_report");
    }

    @FXML
    public void handleQuotationsReport() {
        Main.setView("quotations_report");
    }
    
    @FXML
    public void handleCompanyDetails() {
        Main.setView("edit_company_details");
    }

    @FXML
    public void handleQuotation() {
        Main.setView("new_quotation");
    }

    @FXML
    public void handleProformaInvoice() {
        Main.setView("new_proforma_invoice");
    }

    @FXML
    public void handleBillOfSupply() {
        Main.setView("new_bill_of_supply");
    }

    @FXML
    public void handleDeliveryNote() {
        Main.setView("new_delivery_note");
    }

    @FXML
    public void handleCreditNotesReport() {
        Main.setView("credit_notes_report");
    }

    @FXML
    public void handleDebitNotesReport() {
        Main.setView("debit_notes_report");
    }

    @FXML
    public void handlePaymentDocument() {
        Main.setView("new_payment_document");
    }

    @FXML
    public void handlePaymentDocumentsReport() {
        Main.setView("payment_documents_report");
    }

    @FXML
    public void handleToolsInfo() {
        showInfoAlert("Tools", "Backup, Restore, GSTR Reports and Inventory features are coming soon.");
    }

    @FXML
    public void handlePOSInfo() {
        showInfoAlert("POS", "Point of Sale module will be available in a future update.");
    }

    @FXML
    public void handleHelpInfo() {
        showInfoAlert("Help", "For support, visit our website or email support@shinebilling.com");
    }

    @FXML
    public void handlePremiumInfo() {
        showInfoAlert("Premium Features", "Unlock advanced features like multi-user, cloud sync, and more. Contact sales for pricing.");
    }

    @FXML
    public void handleContactInfo() {
        showInfoAlert("Contact Us", "Email: support@shinebilling.com\nPhone: +91-9876543210\nWebsite: www.shinebilling.com");
    }

    private void showInfoAlert(String title, String content) {
        javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(title);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
