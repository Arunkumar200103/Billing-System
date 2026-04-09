package com.billing.controller;

import com.billing.Main;
import com.billing.model.*;
import com.billing.repository.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

/**
 * Base controller providing shared logic for all document-type forms
 * (Quotation, Proforma Invoice, Bill of Supply, Delivery Note).
 * Subclasses override getDocumentType() and handleSubmit().
 */
public abstract class BaseDocumentController {

    @FXML protected ComboBox<Customer> clientSelector;
    @FXML protected ComboBox<String> shipToSelector;
    @FXML protected ComboBox<String> placeOfSupplySelector;
    @FXML protected ComboBox<String> paymentTermsSelector;
    @FXML protected ComboBox<Bank> bankSelector;

    @FXML protected ComboBox<Product> productSelector;
    @FXML protected TextField serialNumberField;
    @FXML protected TextField descriptionField;
    @FXML protected ComboBox<String> uomSelector;
    @FXML protected TextField quantityField;
    @FXML protected TextField unitPriceField;
    @FXML protected ComboBox<String> taxSelector;
    @FXML protected ComboBox<String> shippingTaxSelector;
    @FXML protected ComboBox<String> tdsSelector;
    @FXML protected Label totalLabel;

    @FXML protected TableView<InvoiceItem> documentTable;
    protected final ObservableList<InvoiceItem> documentItems = FXCollections.observableArrayList();

    protected final ProductRepository productRepository = new ProductRepository();
    protected final CustomerRepository customerRepository = new CustomerRepository();
    protected final BankRepository bankRepository = new BankRepository();

    /** Each subclass returns its document type name. */
    protected abstract String getDocumentType();

    @FXML
    public void initialize() {
        setupTable();
        populateClients();
        populateProducts();
        populateStaticDropdowns();
        populateBanks();

        // Listeners
        if (clientSelector != null) {
            clientSelector.setOnAction(e -> handleClientSelection());
            com.billing.util.UIUtils.makeComboBoxSearchable(clientSelector);
        }
        if (productSelector != null) {
            productSelector.setOnAction(e -> autoFillProductDetails());
            com.billing.util.UIUtils.makeComboBoxSearchable(productSelector);
        }

        com.billing.util.UIUtils.makeComboBoxSearchable(shipToSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(placeOfSupplySelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(paymentTermsSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(bankSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(uomSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(taxSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(shippingTaxSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(tdsSelector);
    }

    protected void setupTable() {
        if (documentTable == null) return;

        TableColumn<InvoiceItem, String> colName = new TableColumn<>("Product/Service");
        colName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colName.setPrefWidth(200);

        TableColumn<InvoiceItem, String> colSerial = new TableColumn<>("S/N");
        colSerial.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colSerial.setPrefWidth(100);

        TableColumn<InvoiceItem, Double> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(100);

        TableColumn<InvoiceItem, Integer> colQty = new TableColumn<>("QTY");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setPrefWidth(80);

        TableColumn<InvoiceItem, Double> colGst = new TableColumn<>("GST Amount");
        colGst.setCellValueFactory(new PropertyValueFactory<>("gstAmount"));
        colGst.setPrefWidth(100);

        TableColumn<InvoiceItem, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colTotal.setPrefWidth(120);

        // Delete action column
        TableColumn<InvoiceItem, Void> colAction = new TableColumn<>("Action");
        colAction.setPrefWidth(80);
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button deleteBtn = new Button("✕");
            {
                deleteBtn.getStyleClass().add("btn-small");
                deleteBtn.setStyle("-fx-text-fill: #e3005a; -fx-cursor: hand;");
                deleteBtn.setOnAction(event -> {
                    InvoiceItem item = getTableView().getItems().get(getIndex());
                    documentItems.remove(item);
                    updateGrandTotal();
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : deleteBtn);
            }
        });

        documentTable.getColumns().setAll(colName, colSerial, colPrice, colQty, colGst, colTotal, colAction);
        documentTable.setItems(documentItems);
    }

    protected void populateClients() {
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

    protected void populateProducts() {
        if (productSelector == null) return;
        List<Product> products = productRepository.getAll();
        productSelector.setItems(FXCollections.observableArrayList(products));
        productSelector.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName());
            }
        });
        productSelector.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty || item == null ? "" : item.getName());
            }
        });
    }

    protected void populateStaticDropdowns() {
        if (placeOfSupplySelector != null) {
            placeOfSupplySelector.setItems(FXCollections.observableArrayList(
                "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh", "Goa", "Gujarat",
                "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka", "Kerala", "Madhya Pradesh",
                "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab",
                "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura", "Uttar Pradesh",
                "Uttarakhand", "West Bengal", "Delhi", "Chandigarh", "Puducherry", "Ladakh", "Jammu & Kashmir"
            ));
        }

        if (paymentTermsSelector != null) {
            paymentTermsSelector.setItems(FXCollections.observableArrayList(
                "Due on Receipt", "Net 15", "Net 30", "Net 60", "Specified Date"
            ));
        }

        if (uomSelector != null) {
            uomSelector.setItems(FXCollections.observableArrayList(
                "Pcs", "Nos", "Kg", "Box", "Set", "Mtr", "Bag"
            ));
        }

        ObservableList<String> taxRates = FXCollections.observableArrayList("0 %", "5 %", "12 %", "18 %", "28 %");
        if (taxSelector != null) taxSelector.setItems(taxRates);
        if (shippingTaxSelector != null) shippingTaxSelector.setItems(FXCollections.observableArrayList("0 %", "5 %", "12 %", "18 %", "28 %"));
        if (tdsSelector != null) tdsSelector.setItems(FXCollections.observableArrayList("None", "TDS 1%", "TDS 2%", "TDS 10%"));
    }

    protected void populateBanks() {
        if (bankSelector == null) return;
        List<Bank> banks = bankRepository.getAll();
        bankSelector.setItems(FXCollections.observableArrayList(banks));
    }

    protected void handleClientSelection() {
        Customer selected = clientSelector.getValue();
        if (selected != null && shipToSelector != null) {
            shipToSelector.setItems(FXCollections.observableArrayList(selected.getAddress()));
            shipToSelector.getSelectionModel().select(0);
        }
    }

    protected void autoFillProductDetails() {
        Product selected = productSelector.getValue();
        if (selected != null) {
            if (unitPriceField != null) unitPriceField.setText(String.valueOf(selected.getPrice()));
            if (quantityField != null) quantityField.setText("1");
            if (taxSelector != null) taxSelector.setValue(String.format("%.0f %%", selected.getGstPercent()));
            if (uomSelector != null) uomSelector.setValue("Pcs");
            if (serialNumberField != null) serialNumberField.setText(selected.getSerialNumber());
        }
    }

    @FXML
    public void handleAddProduct() {
        Product product = productSelector.getValue();
        if (product == null) {
            showAlert("Warning", "Please select a product first.");
            return;
        }

        try {
            int qty = Integer.parseInt(quantityField.getText());
            double price = Double.parseDouble(unitPriceField.getText());

            double taxRate = 0;
            if (taxSelector != null && taxSelector.getValue() != null) {
                String taxStr = taxSelector.getValue().replace(" %", "");
                taxRate = Double.parseDouble(taxStr);
            }

            double gstAmount = (price * qty * taxRate) / 100.0;
            double total = (price * qty) + gstAmount;
            
            String serialNo = (serialNumberField != null && serialNumberField.getText() != null) ? serialNumberField.getText().trim() : product.getSerialNumber();

            InvoiceItem item = new InvoiceItem(0, 0, product.getId(), product.getName(), qty, price, gstAmount, total, serialNo);
            documentItems.add(item);
            updateGrandTotal();

            // Clear fields
            productSelector.setValue(null);
            if (unitPriceField != null) unitPriceField.clear();
            if (quantityField != null) quantityField.setText("1");
            if (serialNumberField != null) serialNumberField.clear();
            if (descriptionField != null) descriptionField.clear();
        } catch (Exception e) {
            showAlert("Error", "Invalid input. Please check quantity and price.");
        }
    }

    protected void updateGrandTotal() {
        if (totalLabel == null) return;
        double total = documentItems.stream().mapToDouble(InvoiceItem::getTotalAmount).sum();
        totalLabel.setText("₹ " + String.format("%.2f", total));
    }

    @FXML
    public void handleOpenAddProduct() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/billing/ui/add_product.fxml")
            );
            javafx.scene.Parent root = loader.load();

            AddProductController controller = loader.getController();

            javafx.stage.Stage dialogStage = new javafx.stage.Stage();
            dialogStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            dialogStage.initStyle(javafx.stage.StageStyle.UNDECORATED);
            dialogStage.setTitle("Add Product/Service");
            dialogStage.setScene(new javafx.scene.Scene(root));
            dialogStage.setResizable(false);
            dialogStage.showAndWait();

            // If product was saved, refresh the product dropdown
            if (controller.isSaved()) {
                populateProducts();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not open Add Product dialog.");
        }
    }

    @FXML
    public abstract void handleSubmit();

    @FXML
    public void goBack() {
        Main.setView("dashboard");
    }

    protected void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
}
