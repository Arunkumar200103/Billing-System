package com.billing.controller;

import com.billing.model.Customer;
import com.billing.repository.CustomerRepository;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.util.List;

public class AddClientController {

    // Left-column fields
    @FXML private TextField clientNameField;
    @FXML private TextField contactNameField;
    @FXML private TextField phoneField;
    @FXML private TextField emailField;
    @FXML private TextField gstinField;
    @FXML private TextField tinField;
    @FXML private TextField panField;
    @FXML private TextField vatNoField;
    @FXML private TextArea  billingAddressArea;
    @FXML private ComboBox<String> cityCombo;
    @FXML private ComboBox<String> stateCombo;
    @FXML private TextField pinCodeField;
    @FXML private TextField countryField;
    @FXML private TextField privateDetailsField;
    @FXML private TextField otherDetailsField;
    @FXML private TextField openingBalanceField;

    // Right-column controls
    @FXML private ComboBox<String> currencyCombo;
    @FXML private CheckBox useAsVendorCheck;
    @FXML private CheckBox sezCheck;
    @FXML private CheckBox shipCheck;

    private final CustomerRepository repo = new CustomerRepository();
    private boolean saved = false;
    private int editingClientId = -1;

    @FXML
    public void initialize() {
        currencyCombo.setItems(FXCollections.observableArrayList(
                "Indian rupee (INR)", "US Dollar (USD)", "Euro (EUR)",
                "British Pound (GBP)", "Japanese Yen (JPY)", "UAE Dirham (AED)"
        ));
        currencyCombo.getSelectionModel().select("Indian rupee (INR)");

        List<String> indianStates = List.of(
                "", "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar",
                "Chhattisgarh", "Goa", "Gujarat", "Haryana", "Himachal Pradesh",
                "Jharkhand", "Karnataka", "Kerala", "Madhya Pradesh", "Maharashtra",
                "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha",
                "Punjab", "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana",
                "Tripura", "Uttar Pradesh", "Uttarakhand", "West Bengal",
                "Delhi", "Jammu and Kashmir", "Ladakh", "Puducherry"
        );
        stateCombo.setItems(FXCollections.observableArrayList(indianStates));
        cityCombo.setEditable(true);  // allow free-form city entry
        cityCombo.setItems(FXCollections.observableArrayList(
                "", "Mumbai", "Delhi", "Bangalore", "Hyderabad", "Chennai",
                "Kolkata", "Pune", "Ahmedabad", "Jaipur", "Surat"
        ));
    }

    public void setEditMode(Customer customer) {
        if (customer == null) return;
        editingClientId = customer.getId();
        clientNameField.setText(customer.getName());
        contactNameField.setText(customer.getContactName());
        phoneField.setText(customer.getPhone());
        emailField.setText(customer.getEmail());
        gstinField.setText(customer.getGstNumber());
        tinField.setText(customer.getTin());
        panField.setText(customer.getPan());
        vatNoField.setText(customer.getVatNo());
        billingAddressArea.setText(customer.getAddress());
        cityCombo.setValue(customer.getCity());
        stateCombo.setValue(customer.getState());
        pinCodeField.setText(customer.getPinCode());
        countryField.setText(customer.getCountry());
        currencyCombo.setValue(customer.getCurrency());
        privateDetailsField.setText(customer.getPrivateDetails());
        otherDetailsField.setText(customer.getOtherDetails());
        openingBalanceField.setText(String.valueOf(customer.getOpeningBalance()));
        sezCheck.setSelected(customer.isSez());
        useAsVendorCheck.setSelected(customer.isUseAsVendor());
        shipCheck.setSelected(customer.isShipToDifferentAddress());
    }

    @FXML
    public void handleSave() {
        String name = clientNameField.getText() == null ? "" : clientNameField.getText().trim();
        if (name.isEmpty()) {
            showError("Client Name is required.");
            clientNameField.requestFocus();
            return;
        }

        double openingBalance = 0.0;
        if (openingBalanceField.getText() != null && !openingBalanceField.getText().trim().isEmpty()) {
            try {
                openingBalance = Double.parseDouble(openingBalanceField.getText().trim());
            } catch (NumberFormatException ex) {
                showError("Opening Balance must be a number.");
                return;
            }
        }

        Customer c = new Customer(
                editingClientId > 0 ? editingClientId : 0,
                name,
                text(contactNameField),
                text(phoneField),
                text(emailField),
                text(gstinField),
                text(tinField),
                text(panField),
                text(vatNoField),
                billingAddressArea.getText() == null ? "" : billingAddressArea.getText().trim(),
                cityCombo.getValue() == null ? "" : cityCombo.getValue(),
                stateCombo.getValue() == null ? "" : stateCombo.getValue(),
                text(pinCodeField),
                text(countryField),
                currencyCombo.getValue() == null ? "Indian rupee (INR)" : currencyCombo.getValue(),
                text(privateDetailsField),
                text(otherDetailsField),
                openingBalance,
                sezCheck.isSelected(),
                useAsVendorCheck.isSelected(),
                shipCheck.isSelected()
        );

        if (editingClientId > 0) {
            repo.update(c);
            saved = true;
            closeStage();
        } else {
            int generatedId = repo.save(c);
            if (generatedId > 0) {
                saved = true;
                closeStage();
            } else {
                showError("Failed to save client. Please try again.");
            }
        }
    }

    @FXML
    public void handleCancel() {
        closeStage();
    }

    /** Returns true if the dialog completed a successful save. */
    public boolean isSaved() { return saved; }

    // ── helpers ─────────────────────────────────────────────────────────
    private String text(TextField tf) {
        return tf.getText() == null ? "" : tf.getText().trim();
    }

    private void showError(String msg) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Validation Error");
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }

    private void closeStage() {
        Stage stage = (Stage) clientNameField.getScene().getWindow();
        stage.close();
    }
}
