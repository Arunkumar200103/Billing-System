package com.billing.repository;

import com.billing.db.DatabaseManager;
import com.billing.model.Bank;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BankRepository {

    public List<Bank> getAll() {
        List<Bank> banks = new ArrayList<>();
        String sql = "SELECT * FROM banks ORDER BY name ASC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                banks.add(new Bank(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getString("branch"),
                    rs.getString("account_no"),
                    rs.getString("ifsc")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return banks;
    }
}
