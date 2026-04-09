package com.billing.controller;

import com.billing.model.Invoice;
import com.billing.service.ReportService;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.ColorPicker;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import net.sf.jasperreports.engine.JasperPrint;
import javafx.stage.FileChooser;
import java.io.File;

import java.util.List;

public class PreviewDocumentController {

    @FXML
    private ComboBox<String> zoomComboBox;
    @FXML
    private ComboBox<String> documentLabelComboBox;
    @FXML
    private ComboBox<String> templateComboBox;
    @FXML
    private ColorPicker colorPicker;
    @FXML
    private ScrollPane previewScrollPane;
    @FXML
    private VBox imageContainer;

    private Invoice currentInvoice;
    private JasperPrint currentJasperPrint;
    private ReportService reportService = new ReportService();
    private double currentZoom = 0.667; // default zoom 66.7% as in image

    @FXML
    public void initialize() {
        zoomComboBox.setItems(FXCollections.observableArrayList("33%", "50%", "66.7%", "100%", "150%", "200%"));
        zoomComboBox.setValue("66.7%");

        documentLabelComboBox.setItems(FXCollections.observableArrayList("Original for Recipient",
                "Duplicate for Transporter", "Triplicate for Supplier"));
        documentLabelComboBox.setValue("Original for Recipient");

        templateComboBox.setItems(FXCollections.observableArrayList("Model GST 1", "Model GST 2", "Standard"));
        templateComboBox.setValue("Model GST 2");

        zoomComboBox.setOnAction(e -> {
            String val = zoomComboBox.getValue() != null ? zoomComboBox.getValue().replace("%", "") : "";
            try {
                currentZoom = Double.parseDouble(val) / 100.0;
                applyZoom();
            } catch (NumberFormatException ex) {
            }
        });

        com.billing.util.UIUtils.makeComboBoxSearchable(zoomComboBox);
        com.billing.util.UIUtils.makeComboBoxSearchable(documentLabelComboBox);
        com.billing.util.UIUtils.makeComboBoxSearchable(templateComboBox);
    }

    public void setInvoiceData(Invoice invoice) {
        this.currentInvoice = invoice;
        generatePreview();
    }

    private void generatePreview() {
        imageContainer.getChildren().clear();
        if (currentInvoice != null) {
            currentJasperPrint = reportService.createInvoiceJasperPrint(currentInvoice);
            
            if (currentJasperPrint == null) {
                javafx.scene.control.Label errorLabel = new javafx.scene.control.Label("ERROR: Could not generate invoice preview.\nCheck console for details.");
                errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 16; -fx-padding: 40;");
                imageContainer.getChildren().add(errorLabel);
                return;
            }

            List<Image> pages = reportService.renderJasperPrintToImages(currentJasperPrint);
            
            if (pages.isEmpty()) {
                javafx.scene.control.Label errorLabel = new javafx.scene.control.Label("Report generated with 0 pages.\nPages in JasperPrint: " + currentJasperPrint.getPages().size());
                errorLabel.setStyle("-fx-text-fill: orange; -fx-font-size: 16; -fx-padding: 40;");
                imageContainer.getChildren().add(errorLabel);
                return;
            }

            for (Image pageImage : pages) {
                ImageView imageView = new ImageView(pageImage);
                imageView.setPreserveRatio(true);
                // initial zoom
                imageView.setFitWidth(pageImage.getWidth() * currentZoom);
                imageContainer.getChildren().add(imageView);

                // Drop shadow effect for paper look
                imageView.setStyle("-fx-effect: dropshadow(three-pass-box, rgba(0,0,0,0.8), 10, 0, 0, 0);");
            }
        }
    }

    private void applyZoom() {
        for (javafx.scene.Node node : imageContainer.getChildren()) {
            if (node instanceof ImageView) {
                ImageView iv = (ImageView) node;
                Image img = iv.getImage();
                if (img != null) {
                    iv.setFitWidth(img.getWidth() * currentZoom);
                }
            }
        }
    }

    @FXML
    private void zoomIn() {
        currentZoom += 0.1;
        updateZoomCombo();
        applyZoom();
    }

    @FXML
    private void zoomOut() {
        if (currentZoom > 0.2) {
            currentZoom -= 0.1;
            updateZoomCombo();
            applyZoom();
        }
    }

    private void updateZoomCombo() {
        zoomComboBox.setValue(String.format("%.1f%%", currentZoom * 100));
    }

    @FXML
    private void saveDocument() {
        if (currentInvoice != null && currentJasperPrint != null) {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Save Invoice PDF");
            fileChooser.setInitialFileName("Invoice_" + currentInvoice.getInvoiceNumber() + ".pdf");
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Documents", "*.pdf"));

            Stage stage = (Stage) imageContainer.getScene().getWindow();
            File file = fileChooser.showSaveDialog(stage);

            if (file != null) {
                reportService.generateInvoicePdf(currentInvoice, file.getAbsolutePath());
                // Show success alert
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.INFORMATION);
                alert.setTitle("Success");
                alert.setHeaderText(null);
                alert.setContentText("Invoice saved successfully!");
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void printDocument() {
        if (currentJasperPrint != null) {
            try {
                net.sf.jasperreports.engine.JasperPrintManager.printReport(currentJasperPrint, true);
            } catch (net.sf.jasperreports.engine.JRException e) {
                e.printStackTrace();
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(
                        javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("Print Error");
                alert.setHeaderText("Failed to print document");
                alert.setContentText(e.getMessage());
                alert.showAndWait();
            }
        }
    }

    @FXML
    private void handleWhatsAppShare() {
        if (currentInvoice == null) return;
        
        String phone = "";
        try (java.sql.Connection conn = com.billing.db.DatabaseManager.getConnection();
             java.sql.PreparedStatement pstmt = conn.prepareStatement("SELECT phone FROM customers WHERE id = ?")) {
            pstmt.setInt(1, currentInvoice.getCustomerId());
            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    phone = rs.getString("phone");
                }
            }
        } catch (java.sql.SQLException e) {
            e.printStackTrace();
        }

        if (phone == null || phone.isEmpty()) {
            javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog();
            dialog.setTitle("WhatsApp Share");
            dialog.setHeaderText("Customer phone number not found.");
            dialog.setContentText("Please enter phone number (with country code):");
            java.util.Optional<String> result = dialog.showAndWait();
            if (result.isPresent()) {
                phone = result.get();
            } else {
                return;
            }
        }

        String message = "Hi, here is your Invoice " + currentInvoice.getInvoiceNumber() + 
                         " for ₹" + String.format("%.2f", currentInvoice.getTotalAmount()) + ".";
        try {
            String url = "https://wa.me/" + phone.replaceAll("[^0-9]", "") + "?text=" + 
                         java.net.URLEncoder.encode(message, "UTF-8");
            new ProcessBuilder("cmd", "/c", "start", url).start();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void closeWindow() {
        Stage stage = (Stage) imageContainer.getScene().getWindow();
        stage.close();
    }
}
