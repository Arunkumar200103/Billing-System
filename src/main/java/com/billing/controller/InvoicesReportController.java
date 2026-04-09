package com.billing.controller;

import com.billing.Main;
import com.billing.model.Invoice;
import com.billing.repository.InvoiceRepository;
import com.billing.service.ReportService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.PrintWriter;

public class InvoicesReportController {

    @FXML
    private TextField clientSearchField;
    @FXML
    private TextField invoiceSearchField;
    @FXML
    private TextField quickSearchField;
    @FXML
    private ComboBox<String> statusSelector;
    @FXML
    private ComboBox<String> typeSelector;
    @FXML
    private ComboBox<String> citySelector;
    @FXML
    private TableView<Invoice> invoicesTable;

    private final ObservableList<Invoice> invoiceList = FXCollections.observableArrayList();
    private javafx.collections.transformation.FilteredList<Invoice> filteredList;
    private final InvoiceRepository invoiceRepository = new InvoiceRepository();
    private final ReportService reportService = new ReportService();

    @FXML
    public void initialize() {
        filteredList = new javafx.collections.transformation.FilteredList<>(invoiceList, p -> true);
        setupTable();
        loadInvoices();
        populateFilters();

        com.billing.util.UIUtils.makeComboBoxSearchable(statusSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(typeSelector);
        com.billing.util.UIUtils.makeComboBoxSearchable(citySelector);
    }

    private void populateFilters() {
        statusSelector
                .setItems(FXCollections.observableArrayList("All", "Unpaid", "Paid", "Partially Paid", "Overdue"));
        typeSelector.setItems(
                FXCollections.observableArrayList("All", "Invoice", "Credit Note", "Debit Note", "Proforma Invoice"));
        citySelector.setItems(FXCollections.observableArrayList("All", "Mumbai", "Delhi", "Bangalore", "Hyderabad",
                "Ahmedabad", "Chennai"));
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        invoicesTable.getColumns().clear();

        TableColumn<Invoice, String> colNo = new TableColumn<>("Invoice No.");
        colNo.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
        colNo.setPrefWidth(120);

        TableColumn<Invoice, Integer> colCust = new TableColumn<>("Customer ID");
        colCust.setCellValueFactory(new PropertyValueFactory<>("customerId"));
        colCust.setPrefWidth(100);

        TableColumn<Invoice, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setPrefWidth(120);

        TableColumn<Invoice, String> colSN = new TableColumn<>("S/N");
        colSN.setCellValueFactory(
                cellData -> new javafx.beans.property.SimpleStringProperty(cellData.getValue().getSerialNumbers()));
        colSN.setPrefWidth(150);

        TableColumn<Invoice, Double> colTotal = new TableColumn<>("Total");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colTotal.setPrefWidth(120);

        TableColumn<Invoice, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        TableColumn<Invoice, Void> colAction = new TableColumn<>("Action");
        colAction.setPrefWidth(180);
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button payBtn = new Button("Pay");
            private final Button delBtn = new Button("Del");
            private final javafx.scene.layout.HBox pane = new javafx.scene.layout.HBox(5, editBtn, payBtn, delBtn);
            {
                editBtn.setOnAction(event -> {
                    Invoice inv = getTableView().getItems().get(getIndex());
                    handleEditInvoice(inv);
                });
                payBtn.setOnAction(event -> {
                    Invoice inv = getTableView().getItems().get(getIndex());
                    handleMarkPaid(inv);
                });
                delBtn.setOnAction(event -> {
                    Invoice inv = getTableView().getItems().get(getIndex());
                    handleDeleteInvoice(inv);
                });
                editBtn.getStyleClass().add("btn-small");
                payBtn.getStyleClass().add("btn-small");
                delBtn.getStyleClass().add("btn-small");
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Invoice inv = getTableView().getItems().get(getIndex());
                    payBtn.setText("Paid".equalsIgnoreCase(inv.getStatus()) ? "Unpaid" : "Pay");
                    setGraphic(pane);
                }
            }
        });

        invoicesTable.getColumns().addAll(colNo, colCust, colDate, colSN, colTotal, colStatus, colAction);
        invoicesTable.setItems(filteredList);

        invoicesTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Invoice selected = invoicesTable.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    openPreview(selected);
                }
            }
        });
    }

    private void handleDeleteInvoice(Invoice invoice) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "Are you sure you want to completely delete Invoice: " + invoice.getInvoiceNumber() + "?",
                ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                invoiceRepository.delete(invoice.getId());
                loadInvoices();
                handleSearch();
            }
        });
    }

    private void openPreview(Invoice invoice) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/com/billing/ui/preview_document.fxml"));
            javafx.scene.Parent root = loader.load();

            PreviewDocumentController previewController = loader.getController();
            previewController.setInvoiceData(invoice);

            javafx.stage.Stage previewStage = new javafx.stage.Stage();
            previewStage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            previewStage.setTitle("Preview Invoice");
            previewStage.setScene(new javafx.scene.Scene(root, 1200, 800));
            previewStage.setMaximized(true);
            previewStage.showAndWait();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open Preview.");
            alert.showAndWait();
        }
    }

    private void loadInvoices() {
        invoiceList.clear();
        invoiceList.addAll(invoiceRepository.getAllWithItems());
    }

    @FXML
    private void handleSearch() {
        String invNo = invoiceSearchField.getText();
        String status = statusSelector.getValue();

        filteredList.setPredicate(inv -> {
            boolean matchesInv = invNo == null || invNo.isEmpty()
                    || inv.getInvoiceNumber().toLowerCase().contains(invNo.toLowerCase());
            boolean matchesStatus = status == null || "All".equalsIgnoreCase(status)
                    || status.equalsIgnoreCase(inv.getStatus());
            boolean matchesSN = invNo == null || invNo.isEmpty()
                    || inv.getSerialNumbers().toLowerCase().contains(invNo.toLowerCase());
            return (matchesInv || matchesSN) && matchesStatus;
        });
    }

    @FXML
    public void handleRefresh() {
        loadInvoices();
        handleSearch(); // Maintain current filter
    }

    @FXML
    private void handleReset() {
        clientSearchField.clear();
        invoiceSearchField.clear();
        quickSearchField.clear();
        statusSelector.setValue("All");
        filteredList.setPredicate(p -> true);
    }

    private void handleMarkPaid(Invoice invoice) {
        if ("Paid".equalsIgnoreCase(invoice.getStatus())) {
            // Option to mark unpaid
            try {
                invoiceRepository.updateStatus(invoice.getId(), "Unpaid");
                loadInvoices();
                handleSearch();
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }
            return;
        }

        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/com/billing/ui/add_invoice_payment.fxml"));
            javafx.scene.Parent root = loader.load();

            AddInvoicePaymentController controller = loader.getController();
            controller.setInvoiceData(invoice);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Add Payment");
            stage.setScene(new javafx.scene.Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.isSaved()) {
                loadInvoices();
                handleSearch();
            }
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Error");
            alert.setContentText("Could not open Add Payment dialog.");
            alert.showAndWait();
        }
    }

    private void handleEditInvoice(Invoice invoice) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                    getClass().getResource("/com/billing/ui/new_invoice.fxml"));
            javafx.scene.Parent root = loader.load();

            NewInvoiceController controller = loader.getController();
            controller.setEditMode(invoice);

            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Edit Invoice " + invoice.getInvoiceNumber());
            stage.setScene(new javafx.scene.Scene(root, 1280, 720));
            stage.setMaximized(true);

            // Override goBack behavior if needed: when closed from inside, we just close
            // this stage.
            // Oh wait, inside NewInvoiceController it calls goBack() which does
            // Main.setView("dashboard").
            // But if it's a modal, Main.setView() might change the background app while
            // modal is open.
            // So NewInvoiceController needs to know if it's a modal to just close the
            // stage.
            controller.setModalStage(stage);

            stage.showAndWait();

            loadInvoices();
            handleSearch();
        } catch (Exception e) {
            e.printStackTrace();
            Alert alert = new Alert(Alert.AlertType.ERROR, "Could not open Edit Invoice dialog.");
            alert.showAndWait();
        }
    }

    @FXML
    public void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Invoices to CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("invoices.csv");
        File file = fileChooser.showSaveDialog(invoicesTable.getScene().getWindow());

        if (file != null) {
            try (PrintWriter pw = new PrintWriter(file)) {
                pw.println("Invoice Number,Customer ID,Date,Total Amount,Status");
                for (Invoice inv : filteredList) {
                    pw.printf("%s,%d,%s,%.2f,%s\n",
                            inv.getInvoiceNumber(),
                            inv.getCustomerId(),
                            inv.getDate(),
                            inv.getTotalAmount(),
                            inv.getStatus());
                }
                new Alert(Alert.AlertType.INFORMATION, "Export Successful! File saved to " + file.getAbsolutePath())
                        .showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Failed to export data.").showAndWait();
            }
        }
    }

    @FXML
    public void goBack() {
        Main.setView("dashboard");
    }

    @FXML
    public void goNewInvoice() {
        Main.setView("new_invoice");
    }
}
