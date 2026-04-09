package com.billing.repository;

import com.billing.db.DatabaseManager;
import com.billing.model.Quotation;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class QuotationRepository {

    public void save(Quotation quotation) throws SQLException {
        String sql = "INSERT INTO quotations (quote_number, client_name, total, date) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, quotation.getQuoteNumber());
            pstmt.setString(2, quotation.getClientName());
            pstmt.setDouble(3, quotation.getTotal());
            pstmt.setString(4, quotation.getDate());
            pstmt.executeUpdate();
        }
    }

    public String generateNextQuoteNumber() {
        String sql = "SELECT MAX(id) FROM quotations";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int nextId = rs.getInt(1) + 1;
                return String.format("QT-%04d", nextId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "QT-0001";
    }
}
