package com.billing.controller;

import com.billing.db.DatabaseManager;
import com.billing.model.InvoiceItem;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class DeliveryNoteController extends BaseDocumentController {

    @Override
    protected String getDocumentType() {
        return "Delivery Note";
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

        String docNum = "DN-" + System.currentTimeMillis() % 100000;

        String sql = "INSERT INTO delivery_notes (doc_number, client_name, subtotal, gst_amount, total, date, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, docNum);
            pstmt.setString(2, clientName);
            pstmt.setDouble(3, subtotal);
            pstmt.setDouble(4, gstTotal);
            pstmt.setDouble(5, total);
            pstmt.setString(6, date);
            pstmt.setString(7, "Draft");
            pstmt.executeUpdate();

            showAlert("Success", "Delivery Note " + docNum + " saved successfully!");
            goBack();
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save delivery note.");
        }
    }
}
