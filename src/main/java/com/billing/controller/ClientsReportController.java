package com.billing.controller;

import com.billing.Main;
import com.billing.model.Customer;
import com.billing.repository.CustomerRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.List;
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;

public class ClientsReportController {

    @FXML private TableView<Customer> clientsTable;

    private final ObservableList<Customer> clientList = FXCollections.observableArrayList();
    private final CustomerRepository customerRepository = new CustomerRepository();

    @FXML
    public void initialize() {
        setupTable();
        loadClients();
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        clientsTable.getColumns().clear();

        TableColumn<Customer, Integer> colId = new TableColumn<>("No.");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Customer, String> colName = new TableColumn<>("Client Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(200);

        TableColumn<Customer, String> colContact = new TableColumn<>("Contact Name");
        colContact.setCellValueFactory(new PropertyValueFactory<>("contactName"));
        colContact.setPrefWidth(150);

        TableColumn<Customer, String> colAddress = new TableColumn<>("Billing Address");
        colAddress.setCellValueFactory(new PropertyValueFactory<>("address"));
        colAddress.setPrefWidth(250);

        TableColumn<Customer, String> colEmail = new TableColumn<>("Email");
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colEmail.setPrefWidth(180);

        TableColumn<Customer, String> colPhone = new TableColumn<>("Phone");
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPhone.setPrefWidth(120);

        TableColumn<Customer, String> colPrivate = new TableColumn<>("Private Details");
        colPrivate.setCellValueFactory(new PropertyValueFactory<>("privateDetails"));
        colPrivate.setPrefWidth(150);

        TableColumn<Customer, Void> colAction = new TableColumn<>("Action");
        colAction.setPrefWidth(140);
        colAction.setCellFactory(param -> new javafx.scene.control.TableCell<>() {
            private final javafx.scene.control.Button editBtn = new javafx.scene.control.Button("Edit");
            private final javafx.scene.control.Button delBtn = new javafx.scene.control.Button("Delete");
            private final javafx.scene.layout.HBox pane = new javafx.scene.layout.HBox(5, editBtn, delBtn);
            {
                editBtn.getStyleClass().add("btn-small");
                delBtn.getStyleClass().add("btn-small");
                editBtn.setOnAction(event -> {
                    Customer c = getTableView().getItems().get(getIndex());
                    handleEditClient(c);
                });
                delBtn.setOnAction(event -> {
                    Customer c = getTableView().getItems().get(getIndex());
                    handleDeleteClient(c);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        clientsTable.getColumns().addAll(colId, colName, colContact, colAddress, colEmail, colPhone, colPrivate, colAction);
        clientsTable.setItems(clientList);

        clientsTable.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Customer selected = clientsTable.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    exportClientHistory(selected);
                }
            }
        });
    }

    private void handleEditClient(Customer c) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/billing/ui/add_client.fxml"));
            Parent root = loader.load();
            
            AddClientController controller = loader.getController();
            controller.setEditMode(c);
            
            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Edit Client");
            stage.setScene(new Scene(root));
            stage.showAndWait();

            if (controller.isSaved()) {
                loadClients();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void handleDeleteClient(Customer c) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete '" + c.getName() + "'?", javafx.scene.control.ButtonType.YES, javafx.scene.control.ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == javafx.scene.control.ButtonType.YES) {
                customerRepository.delete(c.getId());
                loadClients();
            }
        });
    }

    private void exportClientHistory(Customer c) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Save Client History PDF");
        fileChooser.setInitialFileName(c.getName().replaceAll("[\\\\/:*?\"<>|]", "_") + "_History.pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Documents", "*.pdf"));
        File file = fileChooser.showSaveDialog(clientsTable.getScene().getWindow());

        if (file != null) {
            boolean success = new com.billing.service.ReportService().generateClientHistoryPdf(c.getId(), file.getAbsolutePath());
            if (success) {
                Alert alert = new Alert(Alert.AlertType.INFORMATION, "PDF Generated Successfully!");
                alert.showAndWait();
            } else {
                Alert alert = new Alert(Alert.AlertType.WARNING, "No history found or failed to generate PDF.");
                alert.showAndWait();
            }
        }
    }

    private void loadClients() {
        clientList.clear();
        List<Customer> customers = customerRepository.getAll();
        clientList.addAll(customers);
    }

    @FXML
    public void openNewClientDialog() {
        try {
            FXMLLoader loader = new FXMLLoader(
                    getClass().getResource("/com/billing/ui/add_client.fxml"));
            Parent root = loader.load();

            Stage dialog = new Stage();
            dialog.setTitle("Add New Client");
            dialog.initModality(Modality.APPLICATION_MODAL);
            dialog.setScene(new Scene(root));
            dialog.setResizable(true);
            dialog.showAndWait();

            // Refresh table whether saved or cancelled
            AddClientController ctrl = loader.getController();
            if (ctrl.isSaved()) {
                loadClients();
            }

        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Clients to CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("clients.csv");
        File file = fileChooser.showSaveDialog(clientsTable.getScene().getWindow());

        if (file != null) {
            try (PrintWriter pw = new PrintWriter(file)) {
                pw.println("Name,Contact Name,Phone,Email,Address");
                for (Customer c : clientList) {
                    pw.printf("%s,%s,%s,%s,%s\n",
                            escapeCSV(c.getName()),
                            escapeCSV(c.getContactName()),
                            escapeCSV(c.getPhone()),
                            escapeCSV(c.getEmail()),
                            escapeCSV(c.getAddress()));
                }
                new Alert(Alert.AlertType.INFORMATION, "Export Successful! File saved to " + file.getAbsolutePath()).showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Failed to export data.").showAndWait();
            }
        }
    }

    @FXML
    public void handleImport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Import Clients from CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showOpenDialog(clientsTable.getScene().getWindow());

        if (file != null) {
            try {
                List<String> lines = Files.readAllLines(file.toPath());
                int imported = 0;
                for (int i = 1; i < lines.size(); i++) { // Skip header
                    String[] data = lines.get(i).split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    if (data.length >= 1) {
                        String name = data[0].replace("\"", "");
                        String contact = data.length > 1 ? data[1].replace("\"", "") : "";
                        String phone = data.length > 2 ? data[2].replace("\"", "") : "";
                        String email = data.length > 3 ? data[3].replace("\"", "") : "";
                        String address = data.length > 4 ? data[4].replace("\"", "") : "";

                        Customer c = new Customer(-1, name, contact, phone, email, "", "", "", "", address, "", "", "", "India", "Indian rupee (INR)", "", "", 0.0, false, false, false);
                        customerRepository.save(c);
                        imported++;
                    }
                }
                loadClients();
                new Alert(Alert.AlertType.INFORMATION, "Import Successful! " + imported + " clients imported.").showAndWait();
            } catch (Exception e) {
                e.printStackTrace();
                new Alert(Alert.AlertType.ERROR, "Failed to import data. Please ensure it is a valid CSV.").showAndWait();
            }
        }
    }

    private String escapeCSV(String value) {
        if (value == null) return "";
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }

    @FXML
    public void goBack() {
        Main.setView("dashboard");
    }
}
