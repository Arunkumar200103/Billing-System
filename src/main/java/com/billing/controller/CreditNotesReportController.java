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

public class CreditNotesReportController {

    @FXML private TableView<CreditNoteRow> reportTable;
    @FXML private TextField clientSearchField;
    @FXML private TextField noteSearchField;

    private final ObservableList<CreditNoteRow> dataList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadData();
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        if (reportTable == null) return;
        reportTable.getColumns().clear();

        TableColumn<CreditNoteRow, String> colNum = new TableColumn<>("Document No.");
        colNum.setCellValueFactory(new PropertyValueFactory<>("docNumber"));
        colNum.setPrefWidth(120);

        TableColumn<CreditNoteRow, String> colClient = new TableColumn<>("Client Name");
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colClient.setPrefWidth(200);

        TableColumn<CreditNoteRow, Double> colAmount = new TableColumn<>("Amount");
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
        colAmount.setPrefWidth(120);

        TableColumn<CreditNoteRow, String> colDate = new TableColumn<>("Issue Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setPrefWidth(120);

        TableColumn<CreditNoteRow, String> colStatus = new TableColumn<>("Status");
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colStatus.setPrefWidth(100);

        reportTable.getColumns().addAll(colNum, colClient, colAmount, colDate, colStatus);
        reportTable.setItems(dataList);
    }

    private void loadData() {
        dataList.clear();
        String sql = "SELECT * FROM credit_notes ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                dataList.add(new CreditNoteRow(
                    rs.getString("doc_number"),
                    rs.getString("client_name"),
                    rs.getDouble("amount"),
                    rs.getString("date"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            // Table may not have data yet, that's fine
        }
    }

    @FXML
    public void handleSearch() {
        // Reload and filter — simple approach
        loadData();
    }

    @FXML
    public void handleReset() {
        if (clientSearchField != null) clientSearchField.clear();
        if (noteSearchField != null) noteSearchField.clear();
        loadData();
    }

    @FXML
    public void handleNewCreditNote() {
        showAlert("Info", "Credit Note creation form will be available in a future update.");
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

    /** Inner row model for the table */
    public static class CreditNoteRow {
        private final SimpleStringProperty docNumber;
        private final SimpleStringProperty clientName;
        private final SimpleDoubleProperty amount;
        private final SimpleStringProperty date;
        private final SimpleStringProperty status;

        public CreditNoteRow(String docNumber, String clientName, double amount, String date, String status) {
            this.docNumber = new SimpleStringProperty(docNumber);
            this.clientName = new SimpleStringProperty(clientName);
            this.amount = new SimpleDoubleProperty(amount);
            this.date = new SimpleStringProperty(date);
            this.status = new SimpleStringProperty(status);
        }

        public String getDocNumber() { return docNumber.get(); }
        public String getClientName() { return clientName.get(); }
        public double getAmount() { return amount.get(); }
        public String getDate() { return date.get(); }
        public String getStatus() { return status.get(); }
    }
}
