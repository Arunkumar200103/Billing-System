package com.billing.controller;

import com.billing.Main;
import com.billing.model.*;
import com.billing.repository.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class NewInvoiceController {

    @FXML private ComboBox<Customer> clientSelector;
    @FXML private ComboBox<String> shipToSelector;
    @FXML private ComboBox<String> placeOfSupplySelector;
    @FXML private ComboBox<String> paymentTermsSelector;
    @FXML private ComboBox<Bank> bankSelector;
    
    @FXML private ComboBox<Product> productSelector;
    @FXML private TextField serialNumberField;
    @FXML private TextField descriptionField;
    @FXML private ComboBox<String> uomSelector;
    @FXML private TextField quantityField;
    @FXML private TextField unitPriceField;
    @FXML private ComboBox<String> taxSelector;
    @FXML private ComboBox<String> shippingTaxSelector;
    @FXML private ComboBox<String> tdsSelector;
    @FXML private Label totalLabel;
    @FXML private Label subtotalLabel;
    @FXML private Label amountReceivedLabel;
    @FXML private CheckBox addPaymentCheckBox;
    
    @FXML private TableView<InvoiceItem> invoiceTable;
    private final ObservableList<InvoiceItem> invoiceItems = FXCollections.observableArrayList();
    
    private double pendingPaymentAmount = 0.0;
    private String pendingPaymentMode = "Cash";
    private String pendingPaymentRef = "";
    
    private int editingInvoiceId = -1;
    private String editingInvoiceNum = "";
    private javafx.stage.Stage modalStage = null;

    private final ProductRepository productRepository = new ProductRepository();
    private final CustomerRepository customerRepository = new CustomerRepository();
    private final InvoiceRepository invoiceRepository = new InvoiceRepository();
    private final BankRepository bankRepository = new BankRepository();

    public void setModalStage(javafx.stage.Stage stage) {
        this.modalStage = stage;
    }

    public void setEditMode(Invoice invoice) {
        this.editingInvoiceId = invoice.getId();
        this.editingInvoiceNum = invoice.getInvoiceNumber();
        
        // Find and select customer
        for (Customer c : clientSelector.getItems()) {
            if (c.getId() == invoice.getCustomerId()) {
                clientSelector.setValue(c);
                break;
            }
        }
        
        // Add items to table
        if (invoice.getItems() != null) {
            invoiceItems.addAll(invoice.getItems());
        }
        
        updateGrandTotal();
    }

    @FXML
    public void initialize() {
        setupTable();
        populateClients();
        populateProducts();
        populateStaticDropdowns();
        populateBanks();
        
        // Listeners
        clientSelector.setOnAction(e -> handleClientSelection());
        productSelector.setOnAction(e -> autoFillProductDetails());
        
        if (addPaymentCheckBox != null) {
            addPaymentCheckBox.setOnAction(e -> handleAddPaymentToggle());
        }

        com.billing.util.UIUtils.makeComboBoxSearchable(clientSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(productSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(shipToSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(placeOfSupplySelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(paymentTermsSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(bankSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(uomSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(taxSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(shippingTaxSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(tdsSelector);
    }

    private void setupTable() {
        TableColumn<InvoiceItem, String> colName = new TableColumn<>("Product/Service");
        colName.setCellValueFactory(new PropertyValueFactory<>("productName"));
        colName.setPrefWidth(200);

        TableColumn<InvoiceItem, String> colPrice = new TableColumn<>("Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(100);

        TableColumn<InvoiceItem, String> colSN = new TableColumn<>("S/N");
        colSN.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colSN.setPrefWidth(100);

        TableColumn<InvoiceItem, Integer> colQty = new TableColumn<>("QTY");
        colQty.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        colQty.setPrefWidth(80);

        TableColumn<InvoiceItem, Double> colGst = new TableColumn<>("GST Amount");
        colGst.setCellValueFactory(new PropertyValueFactory<>("gstAmount"));
        colGst.setPrefWidth(100);

        TableColumn<InvoiceItem, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colTotal.setPrefWidth(120);

        // Add Delete Column
        TableColumn<InvoiceItem, Void> colAction = new TableColumn<>("Del");
        colAction.setPrefWidth(60);
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("X");
            {
                btn.getStyleClass().add("btn-small");
                btn.setStyle("-fx-background-color: #dc3545; -fx-text-fill: white;");
                btn.setOnAction(event -> {
                    InvoiceItem item = getTableView().getItems().get(getIndex());
                    invoiceItems.remove(item);
                    updateGrandTotal();
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : btn);
            }
        });

        invoiceTable.getColumns().setAll(colName, colSN, colPrice, colQty, colGst, colTotal, colAction);
        invoiceTable.setItems(invoiceItems);
    }

    private void populateClients() {
        List<Customer> customers = customerRepository.getAll();
        clientSelector.setItems(FXCollections.observableArrayList(customers));
        // Custom rendering for Customer object
        clientSelector.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getName());
            }
        });
        clientSelector.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Customer item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getName());
            }
        });
    }

    private void populateProducts() {
        List<Product> products = productRepository.getAll();
        productSelector.setItems(FXCollections.observableArrayList(products));
        productSelector.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getName());
            }
        });
        productSelector.setButtonCell(new ListCell<>() {
            @Override protected void updateItem(Product item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? "" : item.getName());
            }
        });
    }

    private void populateStaticDropdowns() {
        placeOfSupplySelector.setItems(FXCollections.observableArrayList(
            "Andhra Pradesh", "Arunachal Pradesh", "Assam", "Bihar", "Chhattisgarh", "Goa", "Gujarat", 
            "Haryana", "Himachal Pradesh", "Jharkhand", "Karnataka", "Kerala", "Madhya Pradesh", 
            "Maharashtra", "Manipur", "Meghalaya", "Mizoram", "Nagaland", "Odisha", "Punjab", 
            "Rajasthan", "Sikkim", "Tamil Nadu", "Telangana", "Tripura", "Uttar Pradesh", 
            "Uttarakhand", "West Bengal", "Delhi", "Chandigarh", "Puducherry", "Ladakh", "Jammu & Kashmir"
        ));

        paymentTermsSelector.setItems(FXCollections.observableArrayList(
            "Due on Receipt", "Net 15", "Net 30", "Net 60", "Specified Date"
        ));

        uomSelector.setItems(FXCollections.observableArrayList(
            "Pcs", "Nos", "Kg", "Box", "Set", "Mtr", "Bag"
        ));

        ObservableList<String> taxRates = FXCollections.observableArrayList("0 %", "5 %", "12 %", "18 %", "28 %");
        taxSelector.setItems(taxRates);
        shippingTaxSelector.setItems(taxRates);

        tdsSelector.setItems(FXCollections.observableArrayList("None", "TDS 1%", "TDS 2%", "TDS 10%"));
    }

    private void populateBanks() {
        List<Bank> banks = bankRepository.getAll();
        bankSelector.setItems(FXCollections.observableArrayList(banks));
    }

    private void handleClientSelection() {
        Customer selected = clientSelector.getValue();
        if (selected != null) {
            shipToSelector.setItems(FXCollections.observableArrayList(selected.getAddress()));
            shipToSelector.getSelectionModel().select(0);
        }
    }

    private void autoFillProductDetails() {
        Product selected = productSelector.getValue();
        if (selected != null) {
            unitPriceField.setText(String.valueOf(selected.getPrice()));
            quantityField.setText("1");
            taxSelector.setValue(String.format("%.0f %%", selected.getGstPercent()));
            uomSelector.setValue("Pcs"); // Default
            if (serialNumberField != null) serialNumberField.setText(selected.getSerialNumber());
        }
    }

    @FXML
    public void handleAddProduct() {
        Product product = productSelector.getValue();
        if (product == null) return;

        try {
            int qty = Integer.parseInt(quantityField.getText());
            double price = Double.parseDouble(unitPriceField.getText());
            
            String taxStr = taxSelector.getValue() != null ? taxSelector.getValue().replace(" %", "") : "0";
            double taxRate = Double.parseDouble(taxStr);
            
            double gstAmount = (price * qty * taxRate) / 100.0;
            double total = (price * qty) + gstAmount;

            String sNum = (serialNumberField != null && serialNumberField.getText() != null) ? serialNumberField.getText().trim() : "";

            InvoiceItem item = new InvoiceItem(0, editingInvoiceId > 0 ? editingInvoiceId : 0, product.getId(), product.getName(), qty, price, gstAmount, total, sNum);
            invoiceItems.add(item);
            updateGrandTotal();

            // Clear
            productSelector.setValue(null);
            unitPriceField.clear();
            quantityField.setText("1");
            if (serialNumberField != null) serialNumberField.clear();
        } catch (Exception e) {
            showAlert("Error", "Invalid input for product.");
        }
    }

    private void updateGrandTotal() {
        double subtotal = invoiceItems.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        double gstTotal = invoiceItems.stream().mapToDouble(InvoiceItem::getGstAmount).sum();
        double grandTotal = subtotal + gstTotal;

        if (subtotalLabel != null) {
            subtotalLabel.setText("₹ " + String.format("%.2f", grandTotal));
        }
        if (amountReceivedLabel != null) {
            amountReceivedLabel.setText("(-) ₹ " + String.format("%.2f", pendingPaymentAmount));
        }

        totalLabel.setText("₹ " + String.format("%.2f", grandTotal));
    }

    @FXML
    public void handleSubmit() {
        Customer customer = clientSelector.getValue();
        if (customer == null || invoiceItems.isEmpty()) {
            showAlert("Error", "Please select a customer and add items.");
            return;
        }

        double subtotal = invoiceItems.stream().mapToDouble(i -> i.getPrice() * i.getQuantity()).sum();
        double gstTotal = invoiceItems.stream().mapToDouble(InvoiceItem::getGstAmount).sum();
        double grandTotal = subtotal + gstTotal;

        String status = pendingPaymentAmount > 0 ? (pendingPaymentAmount >= grandTotal ? "Paid" : "Partially Paid") : "Unpaid";
        
        String invoiceNum = editingInvoiceId > 0 ? editingInvoiceNum : invoiceRepository.generateNextInvoiceNumber();
        Invoice invoice = new Invoice(editingInvoiceId > 0 ? editingInvoiceId : 0, invoiceNum, customer.getId(), subtotal, gstTotal, grandTotal, LocalDate.now().toString(), status);
        invoice.setItems(invoiceItems);

        // Save or Update the invoice to DB first
        try {
            if (editingInvoiceId > 0) {
                invoiceRepository.update(invoice);
            } else {
                invoiceRepository.save(invoice);
            }
            
            // Save payment document if selected
            if (addPaymentCheckBox != null && addPaymentCheckBox.isSelected() && pendingPaymentAmount > 0) {
                String sql = "INSERT INTO payment_documents (doc_number, client_name, type, amount, payment_mode, date, bank_charges, note, status) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
                try (java.sql.Connection conn = com.billing.db.DatabaseManager.getConnection();
                     java.sql.PreparedStatement pstmt = conn.prepareStatement(sql)) {
                    
                    String docNum = "PD-" + invoiceNum;
                    pstmt.setString(1, docNum);
                    pstmt.setString(2, customer.getName());
                    pstmt.setString(3, "Received");
                    pstmt.setDouble(4, pendingPaymentAmount);
                    pstmt.setString(5, pendingPaymentMode);
                    pstmt.setString(6, LocalDate.now().toString());
                    pstmt.setDouble(7, 0.0);
                    pstmt.setString(8, "Payment for Invoice " + invoiceNum + (pendingPaymentRef.isEmpty() ? "" : ". Ref: " + pendingPaymentRef));
                    pstmt.setString(9, "Completed");
                    pstmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert("Database Error", "Failed to save invoice.");
            return;
        }

        // Open Preview Document window
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/billing/ui/preview_document.fxml")
            );
            javafx.scene.Parent root = loader.load();

            PreviewDocumentController previewController = loader.getController();
            previewController.setInvoiceData(invoice);

            javafx.stage.Stage previewStage = new javafx.stage.Stage();
            previewStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            previewStage.setTitle("Preview Invoice");
            previewStage.setScene(new javafx.scene.Scene(root, 1200, 800));
            previewStage.setMaximized(true);
            previewStage.showAndWait();

            goBack();
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Preview Error", "Could not open Preview: " + e.getMessage());
        }
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(content);
        alert.showAndWait();
    }

    private void handleAddPaymentToggle() {
        if (addPaymentCheckBox.isSelected()) {
            boolean success = openPaymentModal();
            if (!success) {
                addPaymentCheckBox.setSelected(false);
            }
        } else {
            pendingPaymentAmount = 0;
            updateGrandTotal();
        }
    }

    private boolean openPaymentModal() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                getClass().getResource("/com/billing/ui/add_invoice_payment.fxml")
            );
            javafx.scene.Parent root = loader.load();

            AddInvoicePaymentController controller = loader.getController();
            controller.setSaveToDb(false);
            
            Customer customer = clientSelector.getValue();
            String cName = customer != null ? customer.getName() : "Draft - Please Select Client";
            controller.setBasicData("To be generated", cName);
            
            double total = invoiceItems.stream().mapToDouble(InvoiceItem::getTotalAmount).sum();
            controller.setAmount(total);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Add Payment");
            stage.setScene(new javafx.scene.Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isSaved()) {
                pendingPaymentAmount = controller.getAmount();
                pendingPaymentMode = controller.getPaymentMode();
                pendingPaymentRef = controller.getReference();
                updateGrandTotal();
                return true;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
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
    public void goBack() {
        if (modalStage != null) {
            modalStage.close();
        } else {
            Main.setView("dashboard");
        }
    }
}
