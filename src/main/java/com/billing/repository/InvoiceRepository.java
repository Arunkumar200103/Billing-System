package com.billing.repository;

import com.billing.db.DatabaseManager;
import com.billing.model.Invoice;
import com.billing.model.InvoiceItem;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceRepository {

    public List<Invoice> getAllWithItems() {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT * FROM invoices ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Invoice invoice = new Invoice(
                        rs.getInt("id"),
                        rs.getString("invoice_number"),
                        rs.getInt("customer_id"),
                        rs.getDouble("subtotal"),
                        rs.getDouble("gst_amount"),
                        rs.getDouble("total_amount"),
                        rs.getString("date"),
                        rs.getString("status"));
                invoice.setItems(getInvoiceItems(invoice.getId()));
                invoices.add(invoice);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return invoices;
    }

    private List<InvoiceItem> getInvoiceItems(int invoiceId) {
        List<InvoiceItem> items = new ArrayList<>();
        String sql = "SELECT ii.*, p.name FROM invoice_items ii JOIN products p ON ii.product_id = p.id WHERE ii.invoice_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, invoiceId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    items.add(new InvoiceItem(
                            rs.getInt("id"),
                            rs.getInt("invoice_id"),
                            rs.getInt("product_id"),
                            rs.getString("name"),
                            rs.getInt("quantity"),
                            rs.getDouble("price"),
                            rs.getDouble("gst_amount"),
                            (rs.getDouble("price") * rs.getInt("quantity")) + rs.getDouble("gst_amount"),
                            rs.getString("serial_number")));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return items;
    }

    public synchronized void save(Invoice invoice) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);

            String sqlInvoice = "INSERT INTO invoices (invoice_number, customer_id, subtotal, gst_amount, total_amount, date, status) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement pstmt = conn.prepareStatement(sqlInvoice, Statement.RETURN_GENERATED_KEYS)) {
                pstmt.setString(1, invoice.getInvoiceNumber());
                pstmt.setInt(2, invoice.getCustomerId());
                pstmt.setDouble(3, invoice.getSubtotal());
                pstmt.setDouble(4, invoice.getGstAmount());
                pstmt.setDouble(5, invoice.getTotalAmount());
                pstmt.setString(6, invoice.getDate());
                pstmt.setString(7, invoice.getStatus());
                pstmt.executeUpdate();

                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    int invoiceId = rs.getInt(1);
                    saveInvoiceItems(conn, invoiceId, invoice.getItems());
                }
            }
            conn.commit();
        } catch (SQLException e) {
            if (conn != null)
                conn.rollback();
            throw e;
        } finally {
            if (conn != null)
                conn.close();
        }
    }

    private void saveInvoiceItems(Connection conn, int invoiceId, List<InvoiceItem> items) throws SQLException {
        String sqlItem = "INSERT INTO invoice_items (invoice_id, product_id, quantity, price, gst_amount, serial_number) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sqlItem)) {
            for (InvoiceItem item : items) {
                pstmt.setInt(1, invoiceId);
                pstmt.setInt(2, item.getProductId());
                pstmt.setInt(3, item.getQuantity());
                pstmt.setDouble(4, item.getPrice());
                pstmt.setDouble(5, item.getGstAmount());
                pstmt.setString(6, item.getSerialNumber());
                pstmt.addBatch();

                // Update stock
                updateStock(conn, item.getProductId(), -item.getQuantity());
            }
            pstmt.executeBatch();
        }
    }

    private void updateStock(Connection conn, int productId, int quantityChange) throws SQLException {
        String sql = "UPDATE products SET stock = stock + ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantityChange);
            pstmt.setInt(2, productId);
            pstmt.executeUpdate();
        }
    }

    public void updateStatus(int invoiceId, String status) throws SQLException {
        String sql = "UPDATE invoices SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            pstmt.setInt(2, invoiceId);
            pstmt.executeUpdate();
        }
    }

    public synchronized void update(Invoice invoice) throws SQLException {
        Connection conn = null;
        try {
            conn = DatabaseManager.getConnection();
            conn.setAutoCommit(false);
            
            // 1. Fetch old items to restore stock
            List<InvoiceItem> oldItems = getInvoiceItems(invoice.getId());

            // 2. Restore stock for old items
            for (InvoiceItem oldItem : oldItems) {
                updateStock(conn, oldItem.getProductId(), oldItem.getQuantity());
            }

            // 3. Delete old items
            String deleteItemsSql = "DELETE FROM invoice_items WHERE invoice_id = ?";
            try (PreparedStatement pstmt = conn.prepareStatement(deleteItemsSql)) {
                pstmt.setInt(1, invoice.getId());
                pstmt.executeUpdate();
            }

            // 4. Update invoice header
            String updateInvoiceSql = "UPDATE invoices SET customer_id=?, subtotal=?, gst_amount=?, total_amount=?, date=?, status=? WHERE id=?";
            try (PreparedStatement pstmt = conn.prepareStatement(updateInvoiceSql)) {
                pstmt.setInt(1, invoice.getCustomerId());
                pstmt.setDouble(2, invoice.getSubtotal());
                pstmt.setDouble(3, invoice.getGstAmount());
                pstmt.setDouble(4, invoice.getTotalAmount());
                pstmt.setString(5, invoice.getDate());
                pstmt.setString(6, invoice.getStatus());
                pstmt.setInt(7, invoice.getId());
                pstmt.executeUpdate();
            }

            // 5. Save new items (this automatically deducts stock)
            saveInvoiceItems(conn, invoice.getId(), invoice.getItems());

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            if (conn != null) conn.close();
        }
    }

    public String generateNextInvoiceNumber() {
        String sql = "SELECT MAX(id) FROM invoices";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                int nextId = rs.getInt(1) + 1;
                return String.format("INV-%04d", nextId);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return "INV-0001";
    }

    public List<Invoice> getInvoicesByCustomerId(int customerId) {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT * FROM invoices WHERE customer_id = ? ORDER BY date ASC, id ASC";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Invoice invoice = new Invoice(
                            rs.getInt("id"),
                            rs.getString("invoice_number"),
                            rs.getInt("customer_id"),
                            rs.getDouble("subtotal"),
                            rs.getDouble("gst_amount"),
                            rs.getDouble("total_amount"),
                            rs.getString("date"),
                            rs.getString("status"));
                    invoice.setItems(getInvoiceItems(invoice.getId()));
                    invoices.add(invoice);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return invoices;
    }

    public void delete(int id) {
        String deleteItemsSql = "DELETE FROM invoice_items WHERE invoice_id = ?";
        String deleteInvoiceSql = "DELETE FROM invoices WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement pstmt1 = conn.prepareStatement(deleteItemsSql);
                 PreparedStatement pstmt2 = conn.prepareStatement(deleteInvoiceSql)) {
                pstmt1.setInt(1, id);
                pstmt1.executeUpdate();
                
                pstmt2.setInt(1, id);
                pstmt2.executeUpdate();
                
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
