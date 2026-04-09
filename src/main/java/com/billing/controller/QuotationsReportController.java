package com.billing.controller;

import com.billing.Main;
import com.billing.db.DatabaseManager;
import com.billing.model.Quotation;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;

public class QuotationsReportController {

    @FXML private TableView<Quotation> quotationsTable;
    private final ObservableList<Quotation> quotationList = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupTable();
        loadQuotations();
    }

    private void setupTable() {
        TableColumn<Quotation, String> colNum = new TableColumn<>("Quote No.");
        colNum.setCellValueFactory(new PropertyValueFactory<>("quoteNumber"));
        colNum.setPrefWidth(120);

        TableColumn<Quotation, String> colClient = new TableColumn<>("Client");
        colClient.setCellValueFactory(new PropertyValueFactory<>("clientName"));
        colClient.setPrefWidth(200);

        TableColumn<Quotation, Double> colTotal = new TableColumn<>("Total Amount");
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));
        colTotal.setPrefWidth(120);

        TableColumn<Quotation, String> colDate = new TableColumn<>("Date");
        colDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colDate.setPrefWidth(150);

        quotationsTable.getColumns().setAll(colNum, colClient, colTotal, colDate);
        quotationsTable.setItems(quotationList);
    }

    private void loadQuotations() {
        quotationList.clear();
        String sql = "SELECT * FROM quotations ORDER BY id DESC";
        try (Connection conn = DatabaseManager.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                quotationList.add(new Quotation(
                    rs.getString("quote_number"),
                    rs.getString("client_name"),
                    rs.getDouble("total"),
                    rs.getString("date")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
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
}
