package com.billing.controller;

import com.billing.db.DatabaseManager;
import com.billing.model.InvoiceItem;
import javafx.fxml.FXML;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class BillOfSupplyController extends BaseDocumentController {

    @Override
    protected String getDocumentType() {
        return "Bill of Supply";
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
        double total = documentItems.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        String date = LocalDate.now().toString();

        String docNum = "BOS-" + System.currentTimeMillis() % 100000;

        String sql = "INSERT INTO bills_of_supply (doc_number, client_name, total, date, status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            conn.setAutoCommit(false); // Enable transaction
            
            pstmt.setString(1, docNum);
            pstmt.setString(2, clientName);
            pstmt.setDouble(3, total);
            pstmt.setString(4, date);
            pstmt.setString(5, "Draft");
            pstmt.executeUpdate();

            // Insert Items
            String itemSql = "INSERT INTO bill_of_supply_items (doc_number, product_id, product_name, quantity, price, gst_amount, total) VALUES (?, ?, ?, ?, ?, ?, ?)";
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

            conn.commit();

            showAlert("Success", "Bill of Supply " + docNum + " saved successfully!");
            goBack();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save bill of supply.");
        }
    }
}
