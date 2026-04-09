package com.billing.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Manages the SQLite database connection and initialization.
 */
public class DatabaseManager {

        private static final String DB_URL = "jdbc:sqlite:billing_system.db";

        /**
         * Initializes the database and creates tables if they don't exist.
         */
        public static void initializeDatabase() {
                try (Connection conn = getConnection();
                                Statement stmt = conn.createStatement()) {

                        // Users Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "username TEXT UNIQUE NOT NULL," +
                                        "password TEXT NOT NULL," +
                                        "role TEXT" +
                                        ")");

                        // Customers Table (full schema)
                        stmt.execute("CREATE TABLE IF NOT EXISTS customers (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "name TEXT NOT NULL," +
                                        "contact_name TEXT," +
                                        "phone TEXT," +
                                        "email TEXT," +
                                        "gst_number TEXT," +
                                        "tin TEXT," +
                                        "pan TEXT," +
                                        "vat_no TEXT," +
                                        "address TEXT," +
                                        "city TEXT," +
                                        "state TEXT," +
                                        "pin_code TEXT," +
                                        "country TEXT DEFAULT 'India'," +
                                        "currency TEXT DEFAULT 'Indian rupee (INR)'," +
                                        "private_details TEXT," +
                                        "other_details TEXT," +
                                        "opening_balance REAL DEFAULT 0," +
                                        "sez INTEGER DEFAULT 0," +
                                        "use_as_vendor INTEGER DEFAULT 0," +
                                        "ship_to_different_address INTEGER DEFAULT 0" +
                                        ")");
                        // Migrate existing customers table (add missing columns safely)
                        String[] newCols = {
                                        "contact_name TEXT", "email TEXT", "tin TEXT", "pan TEXT", "vat_no TEXT",
                                        "city TEXT", "state TEXT", "pin_code TEXT",
                                        "country TEXT DEFAULT 'India'", "currency TEXT DEFAULT 'Indian rupee (INR)'",
                                        "private_details TEXT", "other_details TEXT",
                                        "opening_balance REAL DEFAULT 0",
                                        "sez INTEGER DEFAULT 0", "use_as_vendor INTEGER DEFAULT 0",
                                        "ship_to_different_address INTEGER DEFAULT 0"
                        };
                        for (String col : newCols) {
                                try {
                                        stmt.execute("ALTER TABLE customers ADD COLUMN " + col);
                                } catch (Exception ignored) {
                                }
                        }

                        // Products Table (Updated with GST and Category)
                        stmt.execute("CREATE TABLE IF NOT EXISTS products (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "name TEXT NOT NULL," +
                                        "category TEXT," +
                                        "price REAL," +
                                        "gst_percent REAL," +
                                        "stock INTEGER," +
                                        "hsn_sac TEXT" +
                                        ")");
                        try { stmt.execute("ALTER TABLE products ADD COLUMN hsn_sac TEXT"); } catch (Exception ignored) {}

                        // Invoices Table (Updated with Customer ID and Breakdown)
                        stmt.execute("CREATE TABLE IF NOT EXISTS invoices (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "invoice_number TEXT UNIQUE NOT NULL," +
                                        "customer_id INTEGER," +
                                        "subtotal REAL," +
                                        "gst_amount REAL," +
                                        "total_amount REAL," +
                                        "date TEXT," +
                                        "status TEXT," +
                                        "FOREIGN KEY (customer_id) REFERENCES customers(id)" +
                                        ")");

                        // Invoice Items Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS invoice_items (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "invoice_id INTEGER," +
                                        "product_id INTEGER," +
                                        "quantity INTEGER," +
                                        "price REAL," +
                                        "gst_amount REAL," +
                                        "serial_number TEXT," +
                                        "FOREIGN KEY (invoice_id) REFERENCES invoices(id)," +
                                        "FOREIGN KEY (product_id) REFERENCES products(id)" +
                                        ")");
                        try { stmt.execute("ALTER TABLE invoice_items ADD COLUMN serial_number TEXT"); } catch (Exception ignored) {}

                        // Quotations Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS quotations (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "quote_number TEXT UNIQUE NOT NULL," +
                                        "client_name TEXT," +
                                        "total REAL," +
                                        "date TEXT" +
                                        ")");

                        // Quotation Items Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS quotation_items (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT," +
                                        "product_id INTEGER," +
                                        "product_name TEXT," +
                                        "quantity INTEGER," +
                                        "price REAL," +
                                        "gst_amount REAL," +
                                        "total REAL," +
                                        "FOREIGN KEY (doc_number) REFERENCES quotations(quote_number)," +
                                        "FOREIGN KEY (product_id) REFERENCES products(id)" +
                                        ")");

                        // Company Settings Table (Stores business profile)
                        stmt.execute("CREATE TABLE IF NOT EXISTS company_settings (" +
                                        "id INTEGER PRIMARY KEY," +
                                        "company_name TEXT," +
                                        "address TEXT," +
                                        "phone TEXT," +
                                        "email TEXT," +
                                        "tin TEXT," +
                                        "service_tax_no TEXT," +
                                        "pan TEXT," +
                                        "website TEXT," +
                                        "gstin TEXT," +
                                        "taxation_type TEXT DEFAULT 'Regular'," +
                                        "tax_inclusive TEXT DEFAULT 'No'," +
                                        "currency TEXT DEFAULT 'Indian rupee (INR)'," +
                                        "show_currency_code INTEGER DEFAULT 0," +
                                        "fiscal_year_date TEXT DEFAULT 'April 1'," +
                                        "reset_doc_numbers INTEGER DEFAULT 0," +
                                        "logo_path TEXT," +
                                        "signature_path TEXT," +
                                        "bank_name TEXT," +
                                        "account_no TEXT," +
                                        "ifsc_code TEXT," +
                                        "upi_id TEXT" +
                                        ")");
                        // Migrate company_settings (add new columns safely)
                        String[] companyNewCols = {
                                        "gstin TEXT", "taxation_type TEXT DEFAULT 'Regular'",
                                        "tax_inclusive TEXT DEFAULT 'No'", "currency TEXT DEFAULT 'Indian rupee (INR)'",
                                        "show_currency_code INTEGER DEFAULT 0",
                                        "fiscal_year_date TEXT DEFAULT 'April 1'",
                                        "reset_doc_numbers INTEGER DEFAULT 0", "logo_path TEXT", "signature_path TEXT",
                                        "bank_name TEXT", "account_no TEXT", "ifsc_code TEXT", "upi_id TEXT"
                        };
                        for (String col : companyNewCols) {
                                try {
                                        stmt.execute("ALTER TABLE company_settings ADD COLUMN " + col);
                                } catch (Exception ignored) {
                                }
                        }

                        // Banks Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS banks (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "name TEXT NOT NULL," +
                                        "branch TEXT," +
                                        "account_no TEXT," +
                                        "ifsc TEXT" +
                                        ")");

                        // Proforma Invoices Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS proforma_invoices (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT UNIQUE NOT NULL," +
                                        "client_name TEXT," +
                                        "subtotal REAL," +
                                        "gst_amount REAL," +
                                        "total REAL," +
                                        "date TEXT," +
                                        "status TEXT" +
                                        ")");

                        // Proforma Invoice Items Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS proforma_invoice_items (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT," +
                                        "product_id INTEGER," +
                                        "product_name TEXT," +
                                        "quantity INTEGER," +
                                        "price REAL," +
                                        "gst_amount REAL," +
                                        "total REAL," +
                                        "FOREIGN KEY (doc_number) REFERENCES proforma_invoices(doc_number)," +
                                        "FOREIGN KEY (product_id) REFERENCES products(id)" +
                                        ")");

                        // Bills of Supply Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS bills_of_supply (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT UNIQUE NOT NULL," +
                                        "client_name TEXT," +
                                        "total REAL," +
                                        "date TEXT," +
                                        "status TEXT" +
                                        ")");

                        // Bill of Supply Items Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS bill_of_supply_items (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT," +
                                        "product_id INTEGER," +
                                        "product_name TEXT," +
                                        "quantity INTEGER," +
                                        "price REAL," +
                                        "gst_amount REAL," +
                                        "total REAL," +
                                        "FOREIGN KEY (doc_number) REFERENCES bills_of_supply(doc_number)," +
                                        "FOREIGN KEY (product_id) REFERENCES products(id)" +
                                        ")");

                        // Delivery Notes Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS delivery_notes (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT UNIQUE NOT NULL," +
                                        "client_name TEXT," +
                                        "subtotal REAL," +
                                        "gst_amount REAL," +
                                        "total REAL," +
                                        "date TEXT," +
                                        "status TEXT" +
                                        ")");

                        // Delivery Note Items Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS delivery_note_items (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT," +
                                        "product_id INTEGER," +
                                        "product_name TEXT," +
                                        "quantity INTEGER," +
                                        "price REAL," +
                                        "gst_amount REAL," +
                                        "total REAL," +
                                        "FOREIGN KEY (doc_number) REFERENCES delivery_notes(doc_number)," +
                                        "FOREIGN KEY (product_id) REFERENCES products(id)" +
                                        ")");

                        // Credit Notes Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS credit_notes (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT UNIQUE NOT NULL," +
                                        "client_name TEXT," +
                                        "amount REAL," +
                                        "date TEXT," +
                                        "status TEXT" +
                                        ")");

                        // Debit Notes Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS debit_notes (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT UNIQUE NOT NULL," +
                                        "client_name TEXT," +
                                        "amount REAL," +
                                        "date TEXT," +
                                        "due_date TEXT," +
                                        "status TEXT" +
                                        ")");

                        // Payment Documents Table
                        stmt.execute("CREATE TABLE IF NOT EXISTS payment_documents (" +
                                        "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                                        "doc_number TEXT UNIQUE NOT NULL," +
                                        "client_name TEXT," +
                                        "type TEXT," +
                                        "amount REAL," +
                                        "payment_mode TEXT," +
                                        "date TEXT," +
                                        "bank_charges REAL," +
                                        "note TEXT," +
                                        "status TEXT" +
                                        ")");

                        // Initial Data
                        stmt.execute("INSERT OR IGNORE INTO users (username, password, role) VALUES ('admin', 'admin', 'ADMIN')");
                        stmt.execute("INSERT OR IGNORE INTO customers (name, phone, address, gst_number) VALUES ('Cash Sale', '0000000000', 'Local', 'N/A')");
                        stmt.execute("INSERT OR IGNORE INTO products (name, category, price, gst_percent, stock) VALUES ('Professional Laptop', 'Electronics', 85000.0, 18.0, 10)");
                        stmt.execute("INSERT OR IGNORE INTO products (name, category, price, gst_percent, stock) VALUES ('Wireless Mouse', 'Accessories', 1500.0, 12.0, 50)");
                        stmt.execute("INSERT OR IGNORE INTO banks (name, branch, account_no, ifsc) VALUES ('HDFC Bank', 'Main Branch', '501001234567', 'HDFC0001234')");
                        stmt.execute("INSERT OR IGNORE INTO banks (name, branch, account_no, ifsc) VALUES ('State Bank of India', 'Downtown', '12345678901', 'SBIN0005678')");

                        System.out.println("Database initialized successfully with full schema.");

                } catch (SQLException e) {
                        System.err.println("Database initialization error: " + e.getMessage());
                }
        }

        public static Connection getConnection() throws SQLException {
                return DriverManager.getConnection(DB_URL);
        }
}
