package com.billing.controller;

import com.billing.Main;
import com.billing.db.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import java.io.File;
import java.sql.*;

public class CompanyDetailsController {

    // Company Details tab
    @FXML private TextField companyName;
    @FXML private TextArea address;
    @FXML private TextField phone;
    @FXML private TextField email;
    @FXML private TextField website;
    @FXML private TextField tin;
    @FXML private TextField serviceTaxNo;
    @FXML private TextField pan;

    // Bank Details
    @FXML private TextField bankName;
    @FXML private TextField accountNo;
    @FXML private TextField ifscCode;
    @FXML private TextField upiId;

    // Taxation & Extra Details tab
    @FXML private TextField gstinField;
    @FXML private ComboBox<String> taxationTypeCombo;
    @FXML private ComboBox<String> taxInclusiveCombo;
    @FXML private ComboBox<String> currencyCombo;
    @FXML private CheckBox showCurrencyCodeCheck;
    @FXML private TextField fiscalYearDateField;
    @FXML private CheckBox resetDocNumbersCheck;
    @FXML private ImageView logoPreview;
    @FXML private ImageView signaturePreview;

    private String logoPath = "";
    private String signaturePath = "";

    @FXML
    public void initialize() {
        // Populate combo boxes
        taxationTypeCombo.setItems(FXCollections.observableArrayList(
            "Regular", "Composition Scheme", "Unregistered"
        ));
        taxInclusiveCombo.setItems(FXCollections.observableArrayList("No", "Yes"));
        currencyCombo.setItems(FXCollections.observableArrayList(
            "Indian rupee (INR)", "US Dollar (USD)", "Euro (EUR)", "British Pound (GBP)", "UAE Dirham (AED)"
        ));

        com.billing.util.UIUtils.makeComboBoxSearchable(taxationTypeCombo);
        com.billing.util.UIUtils.makeComboBoxSearchable(taxInclusiveCombo);
        com.billing.util.UIUtils.makeComboBoxSearchable(currencyCombo);

        loadSettings();
    }

    private void loadSettings() {
        String sql = "SELECT * FROM company_settings WHERE id = 1";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                // Company Details tab
                companyName.setText(rs.getString("company_name"));
                address.setText(rs.getString("address"));
                phone.setText(rs.getString("phone"));
                email.setText(rs.getString("email"));
                website.setText(rs.getString("website"));
                tin.setText(rs.getString("tin"));
                serviceTaxNo.setText(rs.getString("service_tax_no"));
                pan.setText(rs.getString("pan"));

                // Taxation tab
                String gstin = rs.getString("gstin");
                if (gstin != null) gstinField.setText(gstin);

                String taxType = rs.getString("taxation_type");
                taxationTypeCombo.setValue(taxType != null ? taxType : "Regular");

                String taxInc = rs.getString("tax_inclusive");
                taxInclusiveCombo.setValue(taxInc != null ? taxInc : "No");

                String currency = rs.getString("currency");
                currencyCombo.setValue(currency != null ? currency : "Indian rupee (INR)");

                showCurrencyCodeCheck.setSelected(rs.getInt("show_currency_code") == 1);

                String fiscalDate = rs.getString("fiscal_year_date");
                fiscalYearDateField.setText(fiscalDate != null ? fiscalDate : "April 1");

                resetDocNumbersCheck.setSelected(rs.getInt("reset_doc_numbers") == 1);

                // Bank Details
                bankName.setText(safe(rs.getString("bank_name")));
                accountNo.setText(safe(rs.getString("account_no")));
                ifscCode.setText(safe(rs.getString("ifsc_code")));
                upiId.setText(safe(rs.getString("upi_id")));

                // Logo
                logoPath = rs.getString("logo_path");
                if (logoPath != null && !logoPath.isEmpty()) {
                    File logoFile = new File(logoPath);
                    if (logoFile.exists()) {
                        logoPreview.setImage(new Image(logoFile.toURI().toString()));
                    }
                } else {
                    logoPath = "";
                }

                // Signature
                signaturePath = rs.getString("signature_path");
                if (signaturePath != null && !signaturePath.isEmpty()) {
                    File sigFile = new File(signaturePath);
                    if (sigFile.exists()) {
                        signaturePreview.setImage(new Image(sigFile.toURI().toString()));
                    }
                } else {
                    signaturePath = "";
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleSave() {
        String sql = "INSERT OR REPLACE INTO company_settings " +
                     "(id, company_name, address, phone, email, website, tin, service_tax_no, pan, " +
                     "gstin, taxation_type, tax_inclusive, currency, show_currency_code, " +
                     "fiscal_year_date, reset_doc_numbers, logo_path, signature_path, " +
                     "bank_name, account_no, ifsc_code, upi_id) " +
                     "VALUES (1, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, companyName.getText());
            pstmt.setString(2, address.getText());
            pstmt.setString(3, phone.getText());
            pstmt.setString(4, email.getText());
            pstmt.setString(5, website.getText());
            pstmt.setString(6, tin.getText());
            pstmt.setString(7, serviceTaxNo.getText());
            pstmt.setString(8, pan.getText());
            pstmt.setString(9, gstinField.getText());
            pstmt.setString(10, taxationTypeCombo.getValue());
            pstmt.setString(11, taxInclusiveCombo.getValue());
            pstmt.setString(12, currencyCombo.getValue());
            pstmt.setInt(13, showCurrencyCodeCheck.isSelected() ? 1 : 0);
            pstmt.setString(14, fiscalYearDateField.getText());
            pstmt.setInt(15, resetDocNumbersCheck.isSelected() ? 1 : 0);
            pstmt.setString(16, logoPath);
            pstmt.setString(17, signaturePath);
            pstmt.setString(18, bankName.getText());
            pstmt.setString(19, accountNo.getText());
            pstmt.setString(20, ifscCode.getText());
            pstmt.setString(21, upiId.getText());
            
            pstmt.executeUpdate();
            
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Success");
            alert.setHeaderText("Settings Saved");
            alert.setContentText("Your company profile has been updated successfully.");
            alert.showAndWait();
            
        } catch (SQLException e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Could not save settings: " + e.getMessage());
            alert.showAndWait();
        }
    }

    @FXML
    public void handleSelectLogo() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Company Logo");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif")
        );
        File file = fileChooser.showOpenDialog(companyName.getScene().getWindow());
        if (file != null) {
            logoPath = file.getAbsolutePath();
            logoPreview.setImage(new Image(file.toURI().toString()));
        }
    }

    @FXML
    public void handleRemoveLogo() {
        logoPath = "";
        logoPreview.setImage(null);
    }

    @FXML
    public void handleSelectSignature() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Select Signature Image");
        fileChooser.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("Image Files", "*.png", "*.jpg", "*.jpeg", "*.bmp", "*.gif")
        );
        File file = fileChooser.showOpenDialog(companyName.getScene().getWindow());
        if (file != null) {
            signaturePath = file.getAbsolutePath();
            signaturePreview.setImage(new Image(file.toURI().toString()));
        }
    }

    @FXML
    public void goBack() {
        try {
            Main.setView("dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private String safe(String val) {
        return val != null ? val : "";
    }
}
