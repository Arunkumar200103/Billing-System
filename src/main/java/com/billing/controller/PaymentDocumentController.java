package com.billing.controller;

import com.billing.Main;
import com.billing.db.DatabaseManager;
import com.billing.model.Customer;
import com.billing.repository.CustomerRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class PaymentDocumentController {

    @FXML private ComboBox<Customer> clientSelector;
    @FXML private ComboBox<String> paymentTypeSelector;
    @FXML private TextField numberField;
    @FXML private TextField referenceField;
    @FXML private TextField amountField;
    @FXML private ComboBox<String> paymentModeSelector;
    @FXML private DatePicker payDatePicker;
    @FXML private TextField bankChargesField;
    @FXML private Label totalLabel;
    @FXML private TextArea noteArea;
    @FXML private Label referenceLabel;

    private final CustomerRepository customerRepository = new CustomerRepository();
    private String editModeDocNumber = null;

    public void setEditMode(com.billing.model.PaymentDocument pd) {
        this.editModeDocNumber = pd.getDocNumber();
        String numOnly = pd.getDocNumber().replace("PD-", "");
        if (numOnly.contains("-")) {
            numOnly = numOnly.substring(0, numOnly.indexOf("-"));
        }
        if (numberField != null) numberField.setText(numOnly);
        
        for (Customer c : clientSelector.getItems()) {
            if (c.getName().equals(pd.getClientName())) {
                clientSelector.setValue(c);
                break;
            }
        }
        
        if (paymentTypeSelector != null) paymentTypeSelector.setValue(pd.getType());
        if (paymentModeSelector != null) paymentModeSelector.setValue(pd.getPaymentMode());
        if (amountField != null) amountField.setText(String.valueOf(pd.getAmount()));
        if (bankChargesField != null) bankChargesField.setText(String.valueOf(pd.getBankCharges()));
        if (noteArea != null) noteArea.setText(pd.getNote());
        
        if (payDatePicker != null && pd.getDate() != null && !pd.getDate().isEmpty()) {
            try {
                payDatePicker.setValue(LocalDate.parse(pd.getDate()));
            } catch (Exception e) {}
        }
        
        updateTotal();
    }

    @FXML
    public void initialize() {
        populateClients();
        populateDropdowns();

        // Auto-update total when amount changes
        if (amountField != null) {
            amountField.textProperty().addListener((obs, oldVal, newVal) -> updateTotal());
        }

        com.billing.util.UIUtils.makeComboBoxSearchable(clientSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(paymentTypeSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(paymentModeSelector);
    }

    private void populateClients() {
        if (clientSelector == null) return;
        List<Customer> customers = customerRepository.getAll();
        clientSelector.setItems(FXCollections.observableArrayList(customers));
        clientSelector.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName());
            }
        });
        clientSelector.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName());
            }
        });
    }

    private void populateDropdowns() {
        if (paymentTypeSelector != null) {
            paymentTypeSelector.setItems(FXCollections.observableArrayList("Received", "Sent"));
            paymentTypeSelector.getSelectionModel().select(0);
        }
        if (paymentModeSelector != null) {
            paymentModeSelector.setItems(FXCollections.observableArrayList("Cash", "Bank Transfer", "Cheque", "UPI", "Credit Card", "Debit Card"));
            paymentModeSelector.getSelectionModel().select(0);
            paymentModeSelector.setOnAction(e -> updatePaymentFields());
        }
        if (payDatePicker != null) {
            payDatePicker.setValue(LocalDate.now());
        }
        updatePaymentFields();
    }

    private void updatePaymentFields() {
        if (paymentModeSelector == null || referenceLabel == null || referenceField == null) return;
        String mode = paymentModeSelector.getValue();
        if ("Cash".equals(mode)) {
            referenceLabel.setText("Receipt No.");
            referenceField.setPromptText("Optional receipt number");
        } else if ("Bank Transfer".equals(mode)) {
            referenceLabel.setText("Bank & Txn ID");
            referenceField.setPromptText("e.g. HDFC-123456");
        } else if ("Cheque".equals(mode)) {
            referenceLabel.setText("Cheque No.");
            referenceField.setPromptText("Enter cheque number");
        } else if ("UPI".equals(mode)) {
            referenceLabel.setText("UPI Txn ID");
            referenceField.setPromptText("Enter UPI transaction ID");
        } else {
            referenceLabel.setText("Reference #");
            referenceField.setPromptText("Reference number");
        }
    }

    private void updateTotal() {
        if (totalLabel == null || amountField == null) return;
        try {
            double amount = amountField.getText().isEmpty() ? 0 : Double.parseDouble(amountField.getText());
            double charges = 0;
            if (bankChargesField != null && !bankChargesField.getText().isEmpty()) {
                charges = Double.parseDouble(bankChargesField.getText());
            }
            totalLabel.setText("₹ " + String.format("%.2f", amount + charges));
        } catch (NumberFormatException e) {
            // ignore
        }
    }

    @FXML
    public void handleSubmit() {
        if (clientSelector == null || clientSelector.getValue() == null) {
            showAlert("Error", "Please select a client.");
            return;
        }
        if (amountField == null || amountField.getText().isEmpty()) {
            showAlert("Error", "Please enter an amount.");
            return;
        }

        try {
            String clientName = clientSelector.getValue().getName();
            String type = paymentTypeSelector != null ? paymentTypeSelector.getValue() : "Received";
            String number = numberField != null ? numberField.getText() : "1";
            double amount = Double.parseDouble(amountField.getText());
            String mode = paymentModeSelector != null ? paymentModeSelector.getValue() : "Cash";
            String date = payDatePicker != null && payDatePicker.getValue() != null ? payDatePicker.getValue().toString() : LocalDate.now().toString();
            double bankCharges = 0;
            if (bankChargesField != null && !bankChargesField.getText().isEmpty()) {
                bankCharges = Double.parseDouble(bankChargesField.getText());
            }
            String note = noteArea != null ? noteArea.getText() : "";

            // Use a fallback timestamp for uniqueness if user left it as "1" or duplicated
            String docNumber = editModeDocNumber != null ? editModeDocNumber : "PD-" + number;
            
            try (Connection conn = DatabaseManager.getConnection()) {
                if (editModeDocNumber != null) {
                    String updateSql = "UPDATE payment_documents SET client_name=?, type=?, amount=?, payment_mode=?, date=?, bank_charges=?, note=? WHERE doc_number=?";
                    try (PreparedStatement pstmt = conn.prepareStatement(updateSql)) {
                        pstmt.setString(1, clientName);
                        pstmt.setString(2, type);
                        pstmt.setDouble(3, amount);
                        pstmt.setString(4, mode);
                        pstmt.setString(5, date);
                        pstmt.setDouble(6, bankCharges);
                        pstmt.setString(7, note);
                        pstmt.setString(8, docNumber);
                        pstmt.executeUpdate();
                    }
                } else {
                    String insertSql = "INSERT INTO payment_documents (doc_number, client_name, type, amount, payment_mode, date, bank_charges, note, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement pstmt = conn.prepareStatement(insertSql)) {
                        pstmt.setString(1, docNumber);
                        pstmt.setString(2, clientName);
                        pstmt.setString(3, type);
                        pstmt.setDouble(4, amount);
                        pstmt.setString(5, mode);
                        pstmt.setString(6, date);
                        pstmt.setDouble(7, bankCharges);
                        pstmt.setString(8, note);
                        pstmt.setString(9, "Completed");
                        
                        try {
                            pstmt.executeUpdate();
                        } catch (SQLException ex) {
                            if (ex.getMessage().contains("UNIQUE")) {
                               docNumber = "PD-" + number + "-" + (System.currentTimeMillis() % 1000);
                               pstmt.setString(1, docNumber);
                               pstmt.executeUpdate();
                            } else {
                               throw ex;
                            }
                        }
                    }
                }

                showAlert("Success", "Payment Document " + docNumber + " saved successfully!");
                
                // Open Receipt Preview
                openReceiptPreview(new com.billing.model.PaymentDocument(
                    0, docNumber, clientName, type, amount, mode, date, bankCharges, note, "Completed"
                ));
            }
        } catch (NumberFormatException e) {
            showAlert("Error", "Please enter valid numeric values for amount.");
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save payment document.\nDetails: " + e.getMessage());
        }
    }

    private javafx.stage.Stage modalStage = null;
    public void setModalStage(javafx.stage.Stage stage) {
        this.modalStage = stage;
    }

    private void openReceiptPreview(com.billing.model.PaymentDocument doc) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/billing/ui/preview_payment_receipt.fxml")
            );
            javafx.scene.Parent root = loader.load();

            PreviewPaymentReceiptController controller = loader.getController();
            controller.setPaymentData(doc);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Preview Payment Receipt");
            stage.setScene(new javafx.scene.Scene(root, 1200, 800));
            stage.setMaximized(true);
            stage.showAndWait();

            goBack();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Preview Error", "Could not open Receipt Preview.");
            goBack();
        }
    }

    @FXML
    public void goBack() {
        if (modalStage != null) {
            modalStage.close();
        } else {
            Main.setView("dashboard");
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
