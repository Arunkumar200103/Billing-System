package com.billing.controller;

import com.billing.db.DatabaseManager;

import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import java.sql.*;

public class AddProductController {

    // Product/Service fieldset
    @FXML private ComboBox<String> typeSelector;
    @FXML private ComboBox<String> uomField;
    @FXML private TextField nameField;
    @FXML private ComboBox<String> categorySelector;
    @FXML private TextField stockField;
    @FXML private TextArea descriptionArea;

    // Product-specific fields
    @FXML private VBox productFieldsBox;
    @FXML private TextField hsnField;
    @FXML private TextField barcodeField;
    @FXML private TextField batchNoField;
    @FXML private TextField serialNoField;
    @FXML private DatePicker expiryDatePicker;
    @FXML private TextField mrpField;

    // Service-specific fields
    @FXML private VBox serviceFieldsBox;
    @FXML private TextField sacField;

    // Sales Information
    @FXML private TextField priceField;
    @FXML private ComboBox<String> gstSelector;
    @FXML private HBox cessRow;
    @FXML private TextField cessField;

    private boolean saved = false;
    private int editingProductId = -1;

    @FXML
    public void initialize() {
        // Type selector: Product or Service
        typeSelector.setItems(FXCollections.observableArrayList("Product", "Service"));
        typeSelector.getSelectionModel().select("Product");

        // UoM options
        uomField.setItems(FXCollections.observableArrayList(
            "", "Pcs", "Nos", "Kg", "Box", "Set", "Mtr", "Bag", "Ltr", "Pair"
        ));

        // GST / Tax rates
        gstSelector.setItems(FXCollections.observableArrayList(
            "", "0 %", "5 %", "12 %", "18 %", "28 %"
        ));

        // Category options
        categorySelector.setItems(FXCollections.observableArrayList(
            "Electronics", "Accessories", "Hardware", "Software", "Office Supplies", "Furniture", "Services"
        ));
        categorySelector.getSelectionModel().select("Electronics");

        // Listen for type changes to toggle Product vs Service fields
        typeSelector.setOnAction(e -> toggleTypeFields());
    }

    public void setEditMode(com.billing.model.Product p) {
        if (p == null) return;
        editingProductId = p.getId();
        nameField.setText(p.getName());
        typeSelector.setValue("Product"); // Or derive from category
        categorySelector.setValue(p.getCategory());
        stockField.setText(String.valueOf(p.getStock()));
        serialNoField.setText(p.getSerialNumber());
        priceField.setText(String.valueOf(p.getPrice()));
        gstSelector.setValue(p.getGstPercent() == 0 ? "0 %" : String.format("%.0f %%", p.getGstPercent()));
        hsnField.setText(p.getHsnSac());
        toggleTypeFields();
    }

    /**
     * Toggle visibility of Product-specific vs Service-specific fields
     * based on the selected Type.
     */
    private void toggleTypeFields() {
        String selectedType = typeSelector.getValue();
        boolean isProduct = "Product".equals(selectedType);

        // Product fields
        productFieldsBox.setVisible(isProduct);
        productFieldsBox.setManaged(isProduct);

        // Service fields
        serviceFieldsBox.setVisible(!isProduct);
        serviceFieldsBox.setManaged(!isProduct);

        // CESS row only for Product
        cessRow.setVisible(isProduct);
        cessRow.setManaged(isProduct);
    }

    @FXML
    public void handleSave() {
        if (validateInput()) {
            try {
                String name = nameField.getText().trim();
                String type = typeSelector.getValue(); // "Product" or "Service"
                double price = priceField.getText().isEmpty() ? 0.0 : Double.parseDouble(priceField.getText());

                double gst = 0.0;
                if (gstSelector.getValue() != null && !gstSelector.getValue().isEmpty()) {
                    gst = Double.parseDouble(gstSelector.getValue().replace(" %", ""));
                }

                String category = categorySelector.getValue();
                int stock = stockField.getText().isEmpty() ? 0 : Integer.parseInt(stockField.getText());
                String serialNo = serialNoField.getText() != null ? serialNoField.getText().trim() : "";
                String hsn = hsnField.getText() != null ? hsnField.getText().trim() : "";

                if (editingProductId > 0) {
                    com.billing.model.Product p = new com.billing.model.Product(editingProductId, name, category, price, gst, stock, serialNo, hsn);
                    new com.billing.repository.ProductRepository().update(p);
                    saved = true;
                } else {
                    // Insert directly and check generated key for success
                    String sql = "INSERT INTO products (name, category, price, gst_percent, stock, serial_number, hsn_sac) VALUES (?,?,?,?,?,?,?)";
                    try (Connection conn = DatabaseManager.getConnection();
                         PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                        ps.setString(1, name);
                        ps.setString(2, category);
                        ps.setDouble(3, price);
                        ps.setDouble(4, gst);
                        ps.setInt(5, stock);
                        ps.setString(6, serialNo);
                        ps.setString(7, hsn);
                        ps.executeUpdate();
                        try (ResultSet keys = ps.getGeneratedKeys()) {
                            if (keys.next() && keys.getInt(1) > 0) {
                                saved = true;
                            }
                        }
                    }
                }

                if (saved) {
                    closeStage();
                } else {
                    showAlert("Error", "Could not save product/service. Please try again.");
                }
            } catch (Exception e) {
                showAlert("Error", "Could not save product/service: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void handleCancel() {
        closeStage();
    }

    public boolean isSaved() {
        return saved;
    }

    private boolean validateInput() {
        if (nameField.getText() == null || nameField.getText().trim().isEmpty()) {
            showAlert("Validation Error", "Product/Service Name is required.");
            return false;
        }
        if (priceField.getText() != null && !priceField.getText().isEmpty()) {
            try {
                Double.parseDouble(priceField.getText());
            } catch (NumberFormatException e) {
                showAlert("Validation Error", "Unit Price must be a valid number.");
                return false;
            }
        }
        return true;
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void closeStage() {
        // Walk up the node tree to find the Stage
        Node[] candidates = {nameField, typeSelector};
        for (Node n : candidates) {
            if (n != null && n.getScene() != null) {
                ((Stage) n.getScene().getWindow()).close();
                return;
            }
        }
    }
}
