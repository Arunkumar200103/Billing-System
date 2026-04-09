package com.billing.controller;

import com.billing.Main;
import com.billing.model.Product;
import com.billing.repository.ProductRepository;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.util.List;

public class ProductsReportController {

    @FXML private TextField nameSearchField;
    @FXML private ComboBox<String> reportTypeSelector;
    @FXML private TableView<Product> productsTable;
    private final ObservableList<Product> productList = FXCollections.observableArrayList();
    private javafx.collections.transformation.FilteredList<Product> filteredList;
    private final ProductRepository productRepository = new ProductRepository();

    @FXML
    public void initialize() {
        filteredList = new javafx.collections.transformation.FilteredList<>(productList, p -> true);
        setupTable();
        loadProducts();
        populateReportTypes();

        com.billing.util.UIUtils.makeComboBoxSearchable(reportTypeSelector);
    }

    private void populateReportTypes() {
        reportTypeSelector.setItems(FXCollections.observableArrayList(
            "Items in Hand", "Low Stock", "Out of Stock", "Service Items", "Archived"
        ));
        reportTypeSelector.getSelectionModel().select(0);
    }

    @FXML
    private void handleSearch() {
        String query = nameSearchField.getText() == null ? "" : nameSearchField.getText().toLowerCase();
        String type = reportTypeSelector.getValue();

        filteredList.setPredicate(p -> {
            boolean matchesName = query.isEmpty() || p.getName().toLowerCase().contains(query);
            boolean matchesType = true;
            if ("Low Stock".equals(type)) matchesType = p.getStock() < 5;
            else if ("Out of Stock".equals(type)) matchesType = p.getStock() <= 0;
            return matchesName && matchesType;
        });
    }

    @FXML
    public void handleRefresh() {
        loadProducts();
        handleSearch(); // Maintain current filter
    }

    @FXML
    private void handleReset() {
        nameSearchField.clear();
        reportTypeSelector.getSelectionModel().select(0);
        filteredList.setPredicate(p -> true);
    }

    @SuppressWarnings("unchecked")
    private void setupTable() {
        productsTable.getColumns().clear();

        TableColumn<Product, Integer> colId = new TableColumn<>("ID");
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colId.setPrefWidth(50);

        TableColumn<Product, String> colName = new TableColumn<>("Product/Service Name");
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colName.setPrefWidth(200);

        TableColumn<Product, String> colCategory = new TableColumn<>("Category");
        colCategory.setCellValueFactory(new PropertyValueFactory<>("category"));
        colCategory.setPrefWidth(120);

        TableColumn<Product, Double> colPrice = new TableColumn<>("Unit Price");
        colPrice.setCellValueFactory(new PropertyValueFactory<>("price"));
        colPrice.setPrefWidth(100);

        TableColumn<Product, Double> colGst = new TableColumn<>("GST %");
        colGst.setCellValueFactory(new PropertyValueFactory<>("gstPercent"));
        colGst.setPrefWidth(80);

        TableColumn<Product, Integer> colStock = new TableColumn<>("Stock");
        colStock.setCellValueFactory(new PropertyValueFactory<>("stock"));
        colStock.setPrefWidth(80);

        TableColumn<Product, String> colSerial = new TableColumn<>("Serial Number");
        colSerial.setCellValueFactory(new PropertyValueFactory<>("serialNumber"));
        colSerial.setPrefWidth(120);

        TableColumn<Product, Void> colAction = new TableColumn<>("Action");
        colAction.setPrefWidth(140);
        colAction.setCellFactory(param -> new TableCell<>() {
            private final Button editBtn = new Button("Edit");
            private final Button delBtn = new Button("Delete");
            private final javafx.scene.layout.HBox pane = new javafx.scene.layout.HBox(5, editBtn, delBtn);
            {
                editBtn.getStyleClass().add("btn-small");
                delBtn.getStyleClass().add("btn-small");
                editBtn.setOnAction(event -> {
                    Product p = getTableView().getItems().get(getIndex());
                    handleEditProduct(p);
                });
                delBtn.setOnAction(event -> {
                    Product p = getTableView().getItems().get(getIndex());
                    handleDeleteProduct(p);
                });
            }
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });

        productsTable.getColumns().addAll(colId, colName, colCategory, colPrice, colGst, colStock, colSerial, colAction);
        productsTable.setItems(filteredList);
    }

    private void handleEditProduct(Product p) {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/billing/ui/add_product.fxml"));
            javafx.scene.Parent root = loader.load();
            
            AddProductController controller = loader.getController();
            controller.setEditMode(p);
            
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Edit Product/Service");
            stage.setScene(new javafx.scene.Scene(root));
            stage.showAndWait();

            if (controller.isSaved()) {
                loadProducts(); 
                handleSearch();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void handleDeleteProduct(Product p) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, "Are you sure you want to delete '" + p.getName() + "'?", ButtonType.YES, ButtonType.NO);
        alert.showAndWait().ifPresent(response -> {
            if (response == ButtonType.YES) {
                productRepository.delete(p.getId());
                loadProducts();
                handleSearch();
            }
        });
    }

    private void loadProducts() {
        productList.clear();
        List<Product> products = productRepository.getAll();
        productList.addAll(products);
    }

    @FXML
    public void handleNewProduct() {
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/billing/ui/add_product.fxml"));
            javafx.scene.Parent root = loader.load();
            
            AddProductController controller = loader.getController();
            javafx.stage.Stage stage = new javafx.stage.Stage();
            stage.initModality(javafx.stage.Modality.APPLICATION_MODAL);
            stage.setTitle("Add New Product/Service");
            stage.setScene(new javafx.scene.Scene(root));
            stage.showAndWait();

            if (controller.isSaved()) {
                loadProducts(); // Refresh Table
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void handleExport() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Export Products to CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        fileChooser.setInitialFileName("products.csv");
        File file = fileChooser.showSaveDialog(productsTable.getScene().getWindow());

        if (file != null) {
            try (PrintWriter pw = new PrintWriter(file)) {
                pw.println("Name,Category,Price,GST Percent,Stock,Serial Number,HSN/SAC");
                for (Product p : productList) {
                    pw.printf("%s,%s,%.2f,%.2f,%d,%s,%s\n",
                            escapeCSV(p.getName()),
                            escapeCSV(p.getCategory()),
                            p.getPrice(),
                            p.getGstPercent(),
                            p.getStock(),
                            escapeCSV(p.getSerialNumber()),
                            escapeCSV(p.getHsnSac()));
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
        fileChooser.setTitle("Import Products from CSV");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV Files", "*.csv"));
        File file = fileChooser.showOpenDialog(productsTable.getScene().getWindow());

        if (file != null) {
            try {
                List<String> lines = Files.readAllLines(file.toPath());
                int imported = 0;
                for (int i = 1; i < lines.size(); i++) { // Skip header
                    String[] data = lines.get(i).split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                    if (data.length >= 3) {
                        String name = data[0].replace("\"", "");
                        String category = data.length > 1 ? data[1].replace("\"", "") : "General";
                        double price = data.length > 2 ? Double.parseDouble(data[2]) : 0.0;
                        double gst = data.length > 3 ? Double.parseDouble(data[3]) : 0.0;
                        int stock = data.length > 4 ? Integer.parseInt(data[4]) : 0;
                        String serial = data.length > 5 ? data[5].replace("\"", "") : "";
                        String hsn = data.length > 6 ? data[6].replace("\"", "") : "";

                        Product p = new Product(-1, name, category, price, gst, stock, serial);
                        p.setHsnSac(hsn);
                        productRepository.add(p);
                        imported++;
                    }
                }
                loadProducts();
                new Alert(Alert.AlertType.INFORMATION, "Import Successful! " + imported + " products imported.").showAndWait();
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
        try {
            Main.setView("dashboard");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
