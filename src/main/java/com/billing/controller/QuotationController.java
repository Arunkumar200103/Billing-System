package com.billing.controller;

import com.billing.db.DatabaseManager;
import com.billing.model.InvoiceItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.fxml.FXML;

public class QuotationController extends BaseDocumentController {

    @Override
    protected String getDocumentType() {
        return "Quotation";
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
        double total = documentItems.stream().mapToDouble(InvoiceItem::getTotalAmount).sum();
        String date = LocalDate.now().toString();

        // Generate quote number
        String quoteNum = "QT-" + System.currentTimeMillis() % 100000;

        String sql = "INSERT INTO quotations (quote_number, client_name, total, date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false); // Enable transaction
            
            pstmt.setString(1, quoteNum);
            pstmt.setString(2, clientName);
            pstmt.setDouble(3, total);
            pstmt.setString(4, date);
            pstmt.executeUpdate();

            // Insert Items
            String itemSql = "INSERT INTO quotation_items (doc_number, product_id, product_name, quantity, price, gst_amount, total) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement itemStmt = conn.prepareStatement(itemSql)) {
                for (InvoiceItem item : documentItems) {
                    itemStmt.setString(1, quoteNum);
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

            showAlert("Success", "Quotation " + quoteNum + " saved successfully!");
            goBack();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save quotation.");
        }
    }
}
