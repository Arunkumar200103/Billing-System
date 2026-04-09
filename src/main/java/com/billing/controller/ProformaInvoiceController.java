package com.billing.controller;

import com.billing.db.DatabaseManager;
import com.billing.model.InvoiceItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.fxml.FXML;

public class ProformaInvoiceController extends BaseDocumentController {

    @Override
    protected String getDocumentType() {
        return "Proforma Invoice";
    }

    @FXML
    @Override
    public void initialize() {
        super.initialize();
    }

    @Override
    public void handleSubmit() {
        if (clientSelector.getValue() == null || documentItems.isEmpty()) {
            showAlert("Error", "Please select a client and add at least one product.");
            return;
        }

        String clientName = clientSelector.getValue().getName();
        double subtotal = documentItems.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        double gstTotal = documentItems.stream().mapToDouble(InvoiceItem::getGstAmount).sum();
        double total = subtotal + gstTotal;
        String date = LocalDate.now().toString();

        String docNum = "PI-" + System.currentTimeMillis() % 100000;

        String sql = "INSERT INTO proforma_invoices (doc_number, client_name, subtotal, gst_amount, total, date, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false); // Enable transaction
            
            pstmt.setString(1, docNum);
            pstmt.setString(2, clientName);
            pstmt.setDouble(3, subtotal);
            pstmt.setDouble(4, gstTotal);
            pstmt.setDouble(5, total);
            pstmt.setString(6, date);
            pstmt.setString(7, "Draft");
            pstmt.executeUpdate();

            // Insert Items
            String itemSql = "INSERT INTO proforma_invoice_items (doc_number, product_id, product_name, quantity, price, gst_amount, total) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                for (InvoiceItem item : documentItems) {
                    itemStmt.setString(1, docNum);
                    itemStmt.setInt(2, item.getProductId());
                    itemStmt.setString(3, item.getProductName());
                    itemStmt.setInt(4, item.getQuantity());
                    itemStmt.setDouble(5, item.getPrice());
                    itemStmt.setDouble(6, item.getGstAmount());
                    itemStmt.setDouble(7, item.getTotalAmount());
                    itemStmt.addBatch();
                }
                itemStmt.executeBatch();
            }

            conn.commit(); // Commit transaction

            showAlert("Success", "Proforma Invoice " + docNum + " saved successfully!");
            goBack();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save proforma invoice.");
        }
    }
}
