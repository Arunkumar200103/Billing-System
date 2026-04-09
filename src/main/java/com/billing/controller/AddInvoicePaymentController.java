package com.billing.controller;

import com.billing.db.DatabaseManager;
import com.billing.model.Customer;
import com.billing.model.Invoice;
import com.billing.repository.CustomerRepository;
import com.billing.repository.InvoiceRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;

public class AddInvoicePaymentController {

    @FXML private TextField invoiceNoField;
    @FXML private TextField customerField;
    @FXML private TextField amountField;
    @FXML private DatePicker payDatePicker;
    @FXML private ComboBox<String> paymentModeSelector;
    @FXML private Label referenceLabel;
    @FXML private TextField referenceField;

    private Invoice currentInvoice;
    private boolean saved = false;
    private boolean saveToDb = true;
    private final CustomerRepository customerRepository = new CustomerRepository();
    private final InvoiceRepository invoiceRepository = new InvoiceRepository();
    private String clientName = "Unknown Client";

    @FXML
    public void initialize() {
        paymentModeSelector.setItems(FXCollections.observableArrayList(
                "Cash", "Bank Transfer", "UPI", "Cheque", "Credit Card", "Debit Card"
        ));
        paymentModeSelector.getSelectionModel().select("Cash");
        payDatePicker.setValue(LocalDate.now());

        paymentModeSelector.setOnAction(e -> updatePaymentFields());
        updatePaymentFields();
        com.billing.util.UIUtils.makeComboBoxSearchable(paymentModeSelector);
    }

    private void updatePaymentFields() {
        String mode = paymentModeSelector.getValue();
        if ("Cash".equals(mode)) {
            referenceLabel.setText("Receipt No:");
            referenceField.setPromptText("Optional receipt number");
        } else if ("Bank Transfer".equals(mode)) {
            referenceLabel.setText("Bank & Txn ID:");
            referenceField.setPromptText("e.g., HDFC - TXN1234");
        } else if ("UPI".equals(mode)) {
            referenceLabel.setText("UPI Txn ID:");
            referenceField.setPromptText("Enter UPI transaction ID");
        } else if ("Cheque".equals(mode)) {
            referenceLabel.setText("Cheque No:");
            referenceField.setPromptText("Enter cheque number");
        } else {
            referenceLabel.setText("Reference #:");
            referenceField.setPromptText("Enter reference");
        }
    }

    public void setInvoiceData(Invoice invoice) {
        this.currentInvoice = invoice;
        invoiceNoField.setText(invoice.getInvoiceNumber());
        amountField.setText(String.valueOf(invoice.getTotalAmount()));
        
        Customer customer = customerRepository.getById(invoice.getCustomerId());
        if (customer != null) {
            clientName = customer.getName();
            customerField.setText(clientName);
        } else {
            customerField.setText("Customer ID: " + invoice.getCustomerId());
        }
    }

    public void setBasicData(String invoiceNo, String customerName) {
        invoiceNoField.setText(invoiceNo);
        customerField.setText(customerName);
        this.clientName = customerName;
    }

    public void setSaveToDb(boolean saveToDb) {
        this.saveToDb = saveToDb;
    }

    public void setAmount(double amount) {
        amountField.setText(String.valueOf(amount));
    }

    public double getAmount() {
        try {
            return Double.parseDouble(amountField.getText());
        } catch (Exception e) {
            return 0;
        }
    }

    public String getPaymentMode() {
        return paymentModeSelector.getValue();
    }

    public String getReference() {
        return referenceField.getText() == null ? "" : referenceField.getText();
    }

    public boolean isSaved() {
        return saved;
    }

    @FXML
    public void handleSave() {
        if (amountField.getText().isEmpty()) {
            showAlert("Error", "Please enter a valid amount.", Alert.AlertType.ERROR);
            return;
        }

        try {
            double amount = Double.parseDouble(amountField.getText());
            String mode = paymentModeSelector.getValue();
            String date = payDatePicker.getValue() != null ? payDatePicker.getValue().toString() : LocalDate.now().toString();
            String ref = referenceField.getText() == null ? "" : referenceField.getText();
            String note = "Payment for Invoice " + (currentInvoice != null && currentInvoice.getInvoiceNumber() != null ? currentInvoice.getInvoiceNumber() : "New") + (ref.isEmpty() ? "" : ". Ref: " + ref);

            if (saveToDb) {
                // 1. Insert into payment_documents
                String sql = "INSERT INTO payment_documents (doc_number, client_name, type, amount, payment_mode, date, bank_charges, note, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (Connection conn = DatabaseManager.getConnection();
                     PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    String docNum = "PD-" + System.currentTimeMillis() % 100000;
                    pstmt.setString(1, docNum);
                    pstmt.setString(2, clientName);
                    pstmt.setString(3, "Received");
                    pstmt.setDouble(4, amount);
                    pstmt.setString(5, mode);
                    pstmt.setString(6, date);
                    pstmt.setDouble(7, 0.0);
                    pstmt.setString(8, note);
                    pstmt.setString(9, "Completed");
                    pstmt.executeUpdate();
                }

                // 2. Update invoice status to Paid
                if (currentInvoice != null) {
                    invoiceRepository.updateStatus(currentInvoice.getId(), "Paid");
                }
            }

            saved = true;
            if (saveToDb) {
                showAlert("Success", "Payment recorded successfully!", Alert.AlertType.INFORMATION);
            }
            closeDialog();

        } catch (NumberFormatException e) {
            showAlert("Error", "Invalid amount entered.", Alert.AlertType.ERROR);
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Error", "Database error occurred while saving payment.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    public void handleCancel() {
        closeDialog();
    }

    private void closeDialog() {
        Stage stage = (Stage) invoiceNoField.getScene().getWindow();
        stage.close();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
