package com.billing.model;

import javafx.beans.property.*;

public class InvoiceItem {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final IntegerProperty invoiceId = new SimpleIntegerProperty();
    private final IntegerProperty productId = new SimpleIntegerProperty();
    private final StringProperty productName = new SimpleStringProperty();
    private final IntegerProperty quantity = new SimpleIntegerProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
    private final DoubleProperty gstAmount = new SimpleDoubleProperty();
    private final DoubleProperty totalAmount = new SimpleDoubleProperty();
    private final StringProperty serialNumber = new SimpleStringProperty();

    public InvoiceItem(int id, int invoiceId, int productId, String productName, int quantity, double price,
            double gstAmount, double totalAmount, String serialNumber) {
        this.id.set(id);
        this.invoiceId.set(invoiceId);
        this.productId.set(productId);
        this.productName.set(productName);
        this.quantity.set(quantity);
        this.price.set(price);
        this.gstAmount.set(gstAmount);
        this.totalAmount.set(totalAmount);
        this.serialNumber.set(serialNumber != null ? serialNumber : "");
    }

    public InvoiceItem(int id, int invoiceId, int productId, String productName, int quantity, double price,
            double gstAmount, double totalAmount) {
        this(id, invoiceId, productId, productName, quantity, price, gstAmount, totalAmount, "");
    }

    public int getId() {
        return id.get();
    }

    public IntegerProperty idProperty() {
        return id;
    }

    public int getInvoiceId() {
        return invoiceId.get();
    }

    public IntegerProperty invoiceIdProperty() {
        return invoiceId;
    }

    public int getProductId() {
        return productId.get();
    }

    public IntegerProperty productIdProperty() {
        return productId;
    }

    public String getProductName() {
        return productName.get();
    }

    public StringProperty productNameProperty() {
        return productName;
    }

    public int getQuantity() {
        return quantity.get();
    }

    public IntegerProperty quantityProperty() {
        return quantity;
    }

    public double getPrice() {
        return price.get();
    }

    public DoubleProperty priceProperty() {
        return price;
    }

    public double getGstAmount() {
        return gstAmount.get();
    }

    public DoubleProperty gstAmountProperty() {
        return gstAmount;
    }

    public double getTotalAmount() {
        return totalAmount.get();
    }

    public DoubleProperty totalAmountProperty() {
        return totalAmount;
    }

    public String getSerialNumber() {
        return serialNumber.get();
    }

    public StringProperty serialNumberProperty() {
        return serialNumber;
    }
}
