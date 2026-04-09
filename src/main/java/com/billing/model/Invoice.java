package com.billing.model;

import javafx.beans.property.*;
import java.util.ArrayList;
import java.util.List;

public class Invoice {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty invoiceNumber = new SimpleStringProperty();
    private final IntegerProperty customerId = new SimpleIntegerProperty();
    private final DoubleProperty subtotal = new SimpleDoubleProperty();
    private final DoubleProperty gstAmount = new SimpleDoubleProperty();
    private final DoubleProperty totalAmount = new SimpleDoubleProperty();
    private final StringProperty date = new SimpleStringProperty();
    private final StringProperty status = new SimpleStringProperty();
    private List<InvoiceItem> items = new ArrayList<>();

    public Invoice(int id, String invoiceNumber, int customerId, double subtotal, double gstAmount, double totalAmount, String date, String status) {
        this.id.set(id);
        this.invoiceNumber.set(invoiceNumber);
        this.customerId.set(customerId);
        this.subtotal.set(subtotal);
        this.gstAmount.set(gstAmount);
        this.totalAmount.set(totalAmount);
        this.date.set(date);
        this.status.set(status);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getInvoiceNumber() { return invoiceNumber.get(); }
    public StringProperty invoiceNumberProperty() { return invoiceNumber; }

    public int getCustomerId() { return customerId.get(); }
    public IntegerProperty customerIdProperty() { return customerId; }

    public double getSubtotal() { return subtotal.get(); }
    public DoubleProperty subtotalProperty() { return subtotal; }

    public double getGstAmount() { return gstAmount.get(); }
    public DoubleProperty gstAmountProperty() { return gstAmount; }

    public double getTotalAmount() { return totalAmount.get(); }
    public DoubleProperty totalAmountProperty() { return totalAmount; }

    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }

    public String getStatus() { return status.get(); }
    public StringProperty statusProperty() { return status; }

    public List<InvoiceItem> getItems() { return items; }
    public void setItems(List<InvoiceItem> items) { this.items = items; }

    public String getSerialNumbers() {
        if (items == null || items.isEmpty()) return "";
        java.util.Set<String> sns = new java.util.HashSet<>();
        for (InvoiceItem item : items) {
            if (item.getSerialNumber() != null && !item.getSerialNumber().trim().isEmpty()) {
                sns.add(item.getSerialNumber().trim());
            }
        }
        return String.join(", ", sns);
    }
}
