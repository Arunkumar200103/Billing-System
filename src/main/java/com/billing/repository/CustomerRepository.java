package com.billing.repository;

import com.billing.db.DatabaseManager;
import com.billing.model.Customer;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepository {

    public List<Customer> getAll() {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                customers.add(fromResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return customers;
    }

    public Customer getById(int id) {
        String sql = "SELECT * FROM customers WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return fromResultSet(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    /** Insert a new customer and return the generated id, or -1 on failure. */
    public int save(Customer c) {
        String sql = "INSERT INTO customers " +
                "(name, contact_name, phone, email, gst_number, tin, pan, vat_no, " +
                "address, city, state, pin_code, country, currency, " +
                "private_details, other_details, opening_balance, sez, use_as_vendor, ship_to_different_address) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getContactName());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getGstNumber());
            ps.setString(6, c.getTin());
            ps.setString(7, c.getPan());
            ps.setString(8, c.getVatNo());
            ps.setString(9, c.getAddress());
            ps.setString(10, c.getCity());
            ps.setString(11, c.getState());
            ps.setString(12, c.getPinCode());
            ps.setString(13, c.getCountry());
            ps.setString(14, c.getCurrency());
            ps.setString(15, c.getPrivateDetails());
            ps.setString(16, c.getOtherDetails());
            ps.setDouble(17, c.getOpeningBalance());
            ps.setInt(18, c.isSez() ? 1 : 0);
            ps.setInt(19, c.isUseAsVendor() ? 1 : 0);
            ps.setInt(20, c.isShipToDifferentAddress() ? 1 : 0);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next())
                    return keys.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1;
    }

    /** Legacy add – kept for backward compatibility. */
    public void add(Customer customer) {
        save(customer);
    }

    private Customer fromResultSet(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                str(rs, "name"),
                str(rs, "contact_name"),
                str(rs, "phone"),
                str(rs, "email"),
                str(rs, "gst_number"),
                str(rs, "tin"),
                str(rs, "pan"),
                str(rs, "vat_no"),
                str(rs, "address"),
                str(rs, "city"),
                str(rs, "state"),
                str(rs, "pin_code"),
                str(rs, "country"),
                str(rs, "currency"),
                str(rs, "private_details"),
                str(rs, "other_details"),
                rs.getDouble("opening_balance"),
                rs.getInt("sez") == 1,
                rs.getInt("use_as_vendor") == 1,
                rs.getInt("ship_to_different_address") == 1);
    }

    private String str(ResultSet rs, String col) {
        try {
            String v = rs.getString(col);
            return v == null ? "" : v;
        } catch (SQLException e) {
            return "";
        }
    }

    public void update(Customer c) {
        String sql = "UPDATE customers SET " +
                "name=?, contact_name=?, phone=?, email=?, gst_number=?, tin=?, pan=?, vat_no=?, " +
                "address=?, city=?, state=?, pin_code=?, country=?, currency=?, " +
                "private_details=?, other_details=?, opening_balance=?, sez=?, use_as_vendor=?, ship_to_different_address=? "
                +
                "WHERE id=?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, c.getName());
            ps.setString(2, c.getContactName());
            ps.setString(3, c.getPhone());
            ps.setString(4, c.getEmail());
            ps.setString(5, c.getGstNumber());
            ps.setString(6, c.getTin());
            ps.setString(7, c.getPan());
            ps.setString(8, c.getVatNo());
            ps.setString(9, c.getAddress());
            ps.setString(10, c.getCity());
            ps.setString(11, c.getState());
            ps.setString(12, c.getPinCode());
            ps.setString(13, c.getCountry());
            ps.setString(14, c.getCurrency());
            ps.setString(15, c.getPrivateDetails());
            ps.setString(16, c.getOtherDetails());
            ps.setDouble(17, c.getOpeningBalance());
            ps.setInt(18, c.isSez() ? 1 : 0);
            ps.setInt(19, c.isUseAsVendor() ? 1 : 0);
            ps.setInt(20, c.isShipToDifferentAddress() ? 1 : 0);
            ps.setInt(21, c.getId());
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public void delete(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
