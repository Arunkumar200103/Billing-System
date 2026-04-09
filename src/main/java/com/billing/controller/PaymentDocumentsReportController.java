package com.billing.controller;

import com.billing.Main;
import com.billing.db.DatabaseManager;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.beans.property.*;

import java.sql.*;

public class PaymentDocumentsReportController {

    @FXML
    private TableView<PaymentDocRow> reportTable;
    @FXML
    private TextField clientSearchField;
    @FXML
    private TextField numberSearchField;

    private final ObservableList<PaymentDocRow> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        if (reportTable == null)
            return;
        reportTable.getColumns().clear();

        TableColumn<PaymentDocRow, String> colNum = new TableColumn<>("Number");
        colNum.setCellValueFactory(new PropertyValueFactory<>("docNumber"));
        colNum.setPrefWidth(120);

        TableColumn<PaymentDocRow, String> colClient = new TableColumn<>("Client/Vendor");
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colClient.setPrefWidth(200);

        TableColumn<PaymentDocRow, String> colType = new TableColumn<>("Type");
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colType.setPrefWidth(100);

        TableColumn<PaymentDocRow, Double> colAmount = new TableColumn<>("Amount");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setPrefWidth(120);

        TableColumn<PaymentDocRow, String> colMode = new TableColumn<>("Payment Mode");
        colMode.setCellValueFactory(new PropertyValueFactory<>("paymentMode"));
        colMode.setPrefWidth(120);

        TableColumn<PaymentDocRow, String> colDate = new TableColumn<>("Pay Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setPrefWidth(120);

        TableColumn<PaymentDocRow, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        TableColumn<PaymentDocRow, Void> colAction = new TableColumn<>("Action");
        colAction.setPrefWidth(120);
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button delBtn = new Button("Del");
            private final javafx.scene.layout.HBox pane = new javafx.scene.layout.HBox(5, editBtn, delBtn);
            {
                editBtn.getStyleClass().add("btn-small");
                delBtn.getStyleClass().add("btn-small");
                editBtn.setOnAction(e -> {
                    PaymentDocRow doc = getTableView().getItems().get(getIndex());
                    handleEditPayment(doc);
                });
                delBtn.setOnAction(e -> {
                    PaymentDocRow doc = getTableView().getItems().get(getIndex());
                    handleDeletePayment(doc);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        reportTable.getColumns().addAll(colNum, colClient, colType, colAmount, colMode, colDate, colStatus, colAction);
        reportTable.setItems(dataList);

        reportTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && !reportTable.getSelectionModel().isEmpty()) {
                PaymentDocRow selected = reportTable.getSelectionModel().getSelectedItem();
                handlePreviewPayment(selected);
            }
        });
    }

    private void loadData() {
        dataList.clear();
        String sql = "SELECT * FROM payment_documents ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getConnection();
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                dataList.add(new PaymentDocRow(
                        rs.getString("doc_number"),
                        rs.getString("client_name"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getString("payment_mode"),
                        rs.getString("date"),
                        rs.getString("status")));
            }
        } catch (SQLException e) {
            // Table may not have data yet
        }
    }

    @FXML
    public void handleSearch() {
        loadData();
    }

    @FXML
    public void handleReset() {
        if (clientSearchField != null)
            clientSearchField.clear();
        if (numberSearchField != null)
            numberSearchField.clear();
        loadData();
    }

    @FXML
    public void handleNewPaymentDocument() {
        Main.setView("new_payment_document");
    }

    @FXML
    public void goBack() {
        Main.setView("dashboard");
    }

    private void showAlert(String title, String content) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    @FXML
    public void handleExport() {
        javafx.stage.FileChooser fileChooser = new javafx.stage.FileChooser();
        fileChooser.setTitle("Export Payment Documents");
        fileChooser.getExtensionFilters().add(new javafx.stage.FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        java.io.File file = fileChooser.showSaveDialog(reportTable.getScene().getWindow());
        if (file != null) {
            try (java.io.PrintWriter writer = new java.io.PrintWriter(file)) {
                writer.println("Number,Client,Type,Amount,Payment Mode,Date,Status");
                for (PaymentDocRow row : dataList) {
                    writer.println(row.getDocNumber() + "," + row.getClientName() + "," + row.getType() + "," +
                            row.getAmount() + "," + row.getPaymentMode() + "," + row.getDate() + "," + row.getStatus());
                }
                showAlert("Export Successful", "Data exported to " + file.getAbsolutePath());
            } catch (Exception e) {
                showAlert("Export Failed", "Could not export data.");
            }
        }
    }

    private void handlePreviewPayment(PaymentDocRow row) {
        if (row == null)
            return;
        try {
            com.billing.model.PaymentDocument doc = getPaymentDocumentFromDB(row.getDocNumber());
            if (doc != null) {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                        getClass().getResource("/com/billing/ui/preview_payment_receipt.fxml"));
                javafx.scene.Parent root = loader.load();
                PreviewPaymentReceiptController controller = loader.getController();
                controller.setPaymentData(doc);

                javafx.stage.Stage stage = new javafx.stage.Stage();
                stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                stage.setTitle("Preview Payment Receipt");
                stage.setScene(new javafx.scene.Scene(root, 1200, 800));
                stage.setMaximized(true);
                stage.showAndWait();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not open preview.");
        }
    }

    private void handleEditPayment(PaymentDocRow row) {
        if (row == null)
            return;
        try {
            com.billing.model.PaymentDocument doc = getPaymentDocumentFromDB(row.getDocNumber());
            if (doc != null) {
                javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(
                        getClass().getResource("/com/billing/ui/new_payment_document.fxml"));
                javafx.scene.Parent root = loader.load();
                PaymentDocumentController controller = loader.getController();
                controller.setEditMode(doc);

                javafx.stage.Stage stage = new javafx.stage.Stage();
                stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
                stage.setTitle("Edit Payment Document - " + doc.getDocNumber());
                stage.setScene(new javafx.scene.Scene(root, 1280, 720));
                stage.setMaximized(true);
                controller.setModalStage(stage);

                stage.showAndWait();
                loadData();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Error", "Could not open edit document window.");
        }
    }

    private void handleDeletePayment(PaymentDocRow row) {
        if (row == null)
            return;
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Delete Payment Document");
        alert.setHeaderText("Delete " + row.getDocNumber() + "?");
        alert.setContentText("Are you sure you want to delete this payment document?");

        if (alert.showAndWait().orElse(null) == ButtonType.OK) {
            try (Connection conn = DatabaseManager.getConnection();
                    PreparedStatement pstmt = conn
                            .prepareStatement("DELETE FROM payment_documents WHERE doc_number = ?")) {
                pstmt.setString(1, row.getDocNumber());
                pstmt.executeUpdate();
                loadData();
            } catch (SQLException e) {
                showAlert("Error", "Could not delete document.");
            }
        }
    }

    private com.billing.model.PaymentDocument getPaymentDocumentFromDB(String docNumber) {
        try (Connection conn = DatabaseManager.getConnection();
                PreparedStatement pstmt = conn
                        .prepareStatement("SELECT * FROM payment_documents WHERE doc_number = ?")) {
            pstmt.setString(1, docNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return new com.billing.model.PaymentDocument(
                            rs.getInt("id"),
                            rs.getString("doc_number"),
                            rs.getString("client_name"),
                            rs.getString("type"),
                            rs.getDouble("amount"),
                            rs.getString("payment_mode"),
                            rs.getString("date"),
                            rs.getDouble("bank_charges"),
                            rs.getString("note"),
                            rs.getString("status"));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static class PaymentDocRow {
        private final SimpleStringProperty docNumber;
        private final SimpleStringProperty clientName;
        private final SimpleStringProperty type;
        private final SimpleDoubleProperty amount;
        private final SimpleStringProperty paymentMode;
        private final SimpleStringProperty date;
        private final SimpleStringProperty status;

        public PaymentDocRow(String docNumber, String clientName, String type, double amount, String paymentMode,
                String date, String status) {
            this.docNumber = new SimpleStringProperty(docNumber);
            this.clientName = new SimpleStringProperty(clientName);
            this.type = new SimpleStringProperty(type);
            this.amount = new SimpleDoubleProperty(amount);
            this.paymentMode = new SimpleStringProperty(paymentMode);
            this.date = new SimpleStringProperty(date);
            this.status = new SimpleStringProperty(status);
        }

        public String getDocNumber() {
            return docNumber.get();
        }

        public String getClientName() {
            return clientName.get();
        }

        public String getType() {
            return type.get();
        }

        public double getAmount() {
            return amount.get();
        }

        public String getPaymentMode() {
            return paymentMode.get();
        }

        public String getDate() {
            return date.get();
        }

        public String getStatus() {
            return status.get();
        }
    }
}
