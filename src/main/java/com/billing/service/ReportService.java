package com.billing.service;

import com.billing.model.Invoice;
import com.billing.model.InvoiceItem;
import net.sf.jasperreports.engine.*;
import net.sf.jasperreports.engine.data.JRBeanCollectionDataSource;
import java.io.InputStream;
import java.util.*;

public class ReportService {

    public JasperPrint createInvoiceJasperPrint(Invoice invoice) {
        try {
            // Load template
            InputStream jrxmlInputStream = getClass()
                    .getResourceAsStream("/com/billing/reports/invoice_template.jrxml");
            if (jrxmlInputStream == null) {
                System.err.println("ERROR: invoice_template.jrxml not found!");
                return null;
            }
            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlInputStream);

            // Parameters
            Map<String, Object> parameters = new HashMap<>();

            // Fetch Company Details
            try (java.sql.Connection conn = com.billing.db.DatabaseManager.getConnection();
                    java.sql.Statement stmt = conn.createStatement();
                    java.sql.ResultSet rs = stmt.executeQuery("SELECT * FROM company_settings WHERE id = 1")) {
                if (rs.next()) {
                    parameters.put("companyName", safe(rs.getString("company_name")));
                    parameters.put("companyAddress", safe(rs.getString("address")));
                    parameters.put("companyPhone", safe(rs.getString("phone")));
                    parameters.put("companyGst", safe(rs.getString("tin")));
                    parameters.put("companyGstin", safe(rs.getString("gstin")));
                    parameters.put("logoPath", safe(rs.getString("logo_path")));
                    parameters.put("signaturePath", safe(rs.getString("signature_path")));
                    parameters.put("bankName", safe(rs.getString("bank_name")));
                    parameters.put("accountNo", safe(rs.getString("account_no")));
                    parameters.put("ifscCode", safe(rs.getString("ifsc_code")));
                    String upi = rs.getString("upi_id");
                    parameters.put("upiId", upi != null ? upi : "0000000000@pts");
                } else {
                    parameters.put("companyName", "My Billing Software");
                    parameters.put("companyAddress", "Default Address");
                    parameters.put("companyPhone", "");
                    parameters.put("companyGst", "");
                    parameters.put("companyGstin", "");
                    parameters.put("logoPath", "");
                    parameters.put("signaturePath", "");
                    parameters.put("bankName", "");
                    parameters.put("accountNo", "");
                    parameters.put("ifscCode", "");
                    parameters.put("upiId", "");
                }
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }

            // Fetch Customer Details
            String customerName = "Customer";
            String customerAddress = "";
            String customerGst = "";
            try (java.sql.Connection conn = com.billing.db.DatabaseManager.getConnection();
                    java.sql.PreparedStatement pstmt = conn.prepareStatement(
                            "SELECT name, address, gst_number, phone FROM customers WHERE id = ?")) {
                pstmt.setInt(1, invoice.getCustomerId());
                java.sql.ResultSet rs = pstmt.executeQuery();
                if (rs.next()) {
                    customerName = safe(rs.getString("name"));
                    customerAddress = safe(rs.getString("address"));
                    customerGst = safe(rs.getString("gst_number"));
                }
            } catch (java.sql.SQLException e) {
                e.printStackTrace();
            }

            parameters.put("invoiceNumber", invoice.getInvoiceNumber());
            parameters.put("customerName", customerName);
            parameters.put("customerAddress", customerAddress);
            parameters.put("customerGst", customerGst);
            parameters.put("date", invoice.getDate());
            parameters.put("subtotal", invoice.getSubtotal());
            parameters.put("gstTotal", invoice.getGstAmount());
            parameters.put("grandTotal", invoice.getTotalAmount());
            parameters.put("documentLabel", "Original for Recipient");
            parameters.put("discountAmount", 0.0);
            parameters.put("totalInWords", convertToWords(invoice.getTotalAmount()));

            // Convert JavaFX property-based items to plain Maps for JasperReports
            List<Map<String, Object>> plainItems = new ArrayList<>();
            if (invoice.getItems() != null) {
                try (java.sql.Connection conn = com.billing.db.DatabaseManager.getConnection();
                        java.sql.PreparedStatement pstmt = conn
                                .prepareStatement("SELECT hsn_sac FROM products WHERE id = ?")) {
                    for (InvoiceItem item : invoice.getItems()) {
                        Map<String, Object> map = new HashMap<>();

                        // Fetch HSN
                        String hsn = "";
                        try {
                            pstmt.setInt(1, item.getProductId());
                            try (java.sql.ResultSet rs = pstmt.executeQuery()) {
                                if (rs.next())
                                    hsn = safe(rs.getString("hsn_sac"));
                            }
                        } catch (Exception ex) {
                            // product might not exist
                        }

                        map.put("productName", safe(item.getProductName()));
                        map.put("quantity", Integer.valueOf(item.getQuantity()));
                        map.put("price", Double.valueOf(item.getPrice()));
                        map.put("gstAmount", Double.valueOf(item.getGstAmount()));
                        map.put("cgstAmount", Double.valueOf(item.getGstAmount() / 2.0));
                        map.put("sgstAmount", Double.valueOf(item.getGstAmount() / 2.0));
                        map.put("totalAmount", Double.valueOf(item.getTotalAmount()));
                        map.put("serialNumber", safe(item.getSerialNumber()));
                        map.put("hsnSac", hsn);
                        plainItems.add(map);
                    }
                } catch (java.sql.SQLException e) {
                    e.printStackTrace();
                }
            }

            // Data Source
            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(plainItems);

            // Fill & Export
            JasperPrint jp = JasperFillManager.fillReport(jasperReport, parameters, dataSource);
            System.out.println("JasperPrint created successfully. Pages: " + jp.getPages().size());
            return jp;

        } catch (Exception e) {
            System.err.println("INVOICE REPORT ERROR: " + e.getClass().getName() + " - " + e.getMessage());
            e.printStackTrace();
            return null;
        }
    }

    public JasperPrint createPaymentReceiptJasperPrint(com.billing.model.PaymentDocument paymentDoc) {
        try {
            InputStream jrxmlInputStream = getClass()
                    .getResourceAsStream("/com/billing/reports/payment_receipt_template.jrxml");
            if (jrxmlInputStream == null)
                return null;
            JasperReport jasperReport = JasperCompileManager.compileReport(jrxmlInputStream);

            Map<String, Object> parameters = new HashMap<>();

            // Fetch Company Details
            try (java.sql.Connection conn = com.billing.db.DatabaseManager.getConnection();
                    java.sql.Statement stmt = conn.createStatement();
                    java.sql.ResultSet rs = stmt.executeQuery("SELECT * FROM company_settings WHERE id = 1")) {
                if (rs.next()) {
                    parameters.put("companyName", safe(rs.getString("company_name")));
                    parameters.put("companyAddress", safe(rs.getString("address")));
                    parameters.put("companyPhone", safe(rs.getString("phone")));
                    parameters.put("companyGst", safe(rs.getString("tin")));
                    parameters.put("companyGstin", safe(rs.getString("gstin")));
                    parameters.put("logoPath", safe(rs.getString("logo_path")));
                    parameters.put("signaturePath", safe(rs.getString("signature_path")));
                }
            } catch (java.sql.SQLException e) {
            }

            parameters.put("invoiceNumber", "Ref: " + safe(paymentDoc.getNote()));
            parameters.put("customerName", safe(paymentDoc.getClientName()));
            parameters.put("date", safe(paymentDoc.getDate()));
            parameters.put("subtotal", paymentDoc.getAmount() + paymentDoc.getBankCharges());
            parameters.put("grandTotal", paymentDoc.getAmount() + paymentDoc.getBankCharges());
            parameters.put("documentLabel", "Payment Receipt");
            parameters.put("discountAmount", 0.0);
            parameters.put("totalInWords", convertToWords(paymentDoc.getAmount() + paymentDoc.getBankCharges()));
            parameters.put("customerAddress", "");
            parameters.put("customerGst", "");

            List<Map<String, Object>> plainItems = new ArrayList<>();
            Map<String, Object> map = new HashMap<>();
            map.put("productName", "Payment for " + paymentDoc.getDocNumber());
            map.put("quantity", Integer.valueOf(1));
            map.put("price", Double.valueOf(paymentDoc.getAmount()));
            map.put("gstAmount", Double.valueOf(0.0));
            map.put("cgstAmount", Double.valueOf(0.0));
            map.put("sgstAmount", Double.valueOf(0.0));
            map.put("totalAmount", Double.valueOf(paymentDoc.getAmount()));
            map.put("serialNumber", safe(paymentDoc.getDate()));
            map.put("hsnSac", "");
            plainItems.add(map);

            JRBeanCollectionDataSource dataSource = new JRBeanCollectionDataSource(plainItems);
            return JasperFillManager.fillReport(jasperReport, parameters, dataSource);

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    public boolean generateInvoicePdf(Invoice invoice, String outputPath) {
        JasperPrint jasperPrint = createInvoiceJasperPrint(invoice);
        if (jasperPrint != null) {
            try {
                JasperExportManager.exportReportToPdfFile(jasperPrint, outputPath);
                System.out.println("Invoice PDF generated: " + outputPath);
                return true;
            } catch (JRException e) {
                e.printStackTrace();
            }
        }
        return false;
    }

    public boolean generateClientHistoryPdf(int customerId, String outputPath) {
        try {
            java.util.List<Invoice> historyInvoices = new com.billing.repository.InvoiceRepository()
                    .getInvoicesByCustomerId(customerId);
            if (historyInvoices == null || historyInvoices.isEmpty()) {
                System.out.println("No history Invoices found for customer.");
                return false;
            }

            java.util.List<JasperPrint> jasperPrintList = new java.util.ArrayList<>();
            for (Invoice inv : historyInvoices) {
                JasperPrint jp = createInvoiceJasperPrint(inv);
                if (jp != null) {
                    jasperPrintList.add(jp);
                }
            }

            if (jasperPrintList.isEmpty()) {
                return false;
            }

            net.sf.jasperreports.engine.export.JRPdfExporter exporter = new net.sf.jasperreports.engine.export.JRPdfExporter();
            exporter.setExporterInput(net.sf.jasperreports.export.SimpleExporterInput.getInstance(jasperPrintList));
            exporter.setExporterOutput(new net.sf.jasperreports.export.SimpleOutputStreamExporterOutput(outputPath));
            net.sf.jasperreports.export.SimplePdfExporterConfiguration configuration = new net.sf.jasperreports.export.SimplePdfExporterConfiguration();
            configuration.setCreatingBatchModeBookmarks(true);
            exporter.setConfiguration(configuration);
            exporter.exportReport();

            System.out.println("Client History PDF generated: " + outputPath);
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public java.util.List<javafx.scene.image.Image> renderJasperPrintToImages(JasperPrint jasperPrint) {
        java.util.List<javafx.scene.image.Image> images = new java.util.ArrayList<>();
        if (jasperPrint == null)
            return images;

        try {
            int pages = jasperPrint.getPages().size();
            System.out.println("Rendering " + pages + " pages to images...");
            for (int i = 0; i < pages; i++) {
                java.awt.Image awtImage = JasperPrintManager.printPageToImage(jasperPrint, i, 2.0f);
                if (awtImage instanceof java.awt.image.BufferedImage) {
                    java.awt.image.BufferedImage bImage = (java.awt.image.BufferedImage) awtImage;
                    java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                    javax.imageio.ImageIO.write(bImage, "png", baos);
                    java.io.ByteArrayInputStream bais = new java.io.ByteArrayInputStream(baos.toByteArray());
                    images.add(new javafx.scene.image.Image(bais));
                    System.out.println("Page " + (i + 1) + " rendered successfully.");
                }
            }
        } catch (Exception e) {
            System.err.println("Error rendering pages to images:");
            e.printStackTrace();
        }
        return images;
    }

    private String safe(String val) {
        return val != null ? val : "";
    }

    private String convertToWords(double amount) {
        long rupees = (long) amount;
        String[] ones = { "", "One", "Two", "Three", "Four", "Five", "Six", "Seven", "Eight", "Nine",
                "Ten", "Eleven", "Twelve", "Thirteen", "Fourteen", "Fifteen", "Sixteen",
                "Seventeen", "Eighteen", "Nineteen" };
        String[] tens = { "", "", "Twenty", "Thirty", "Forty", "Fifty", "Sixty", "Seventy", "Eighty", "Ninety" };

        if (rupees == 0)
            return "Zero Only";

        StringBuilder sb = new StringBuilder();

        if (rupees >= 10000000) {
            sb.append(ones[(int) (rupees / 10000000)]).append(" Crore ");
            rupees %= 10000000;
        }
        if (rupees >= 100000) {
            sb.append(ones[(int) (rupees / 100000)]).append(" Lakh ");
            rupees %= 100000;
        }
        if (rupees >= 1000) {
            int thousands = (int) (rupees / 1000);
            if (thousands >= 20) {
                sb.append(tens[thousands / 10]);
                if (thousands % 10 > 0)
                    sb.append(" ").append(ones[thousands % 10]);
            } else {
                sb.append(ones[thousands]);
            }
            sb.append(" Thousand ");
            rupees %= 1000;
        }
        if (rupees >= 100) {
            sb.append(ones[(int) (rupees / 100)]).append(" Hundred ");
            rupees %= 100;
        }
        if (rupees >= 20) {
            sb.append(tens[(int) (rupees / 10)]);
            if (rupees % 10 > 0)
                sb.append(" ").append(ones[(int) (rupees % 10)]);
        } else if (rupees > 0) {
            sb.append(ones[(int) rupees]);
        }

        return "₹ " + sb.toString().trim() + " Only";
    }
}
