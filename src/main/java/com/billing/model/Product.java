package com.billing.model;

import javafx.beans.property.*;

public class Product {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty category = new SimpleStringProperty();
    private final DoubleProperty price = new SimpleDoubleProperty();
    private final DoubleProperty gstPercent = new SimpleDoubleProperty();
    private final IntegerProperty stock = new SimpleIntegerProperty();
    private final StringProperty serialNumber = new SimpleStringProperty();
    private final StringProperty hsnSac = new SimpleStringProperty();

    public Product(int id, String name, String category, double price, double gstPercent, int stock, String serialNumber, String hsnSac) {
        this.id.set(id);
        this.name.set(name);
        this.category.set(category);
        this.price.set(price);
        this.gstPercent.set(gstPercent);
        this.stock.set(stock);
        this.serialNumber.set(serialNumber != null ? serialNumber : "");
        this.hsnSac.set(hsnSac != null ? hsnSac : "");
    }

    public Product(int id, String name, String category, double price, double gstPercent, int stock, String serialNumber) {
        this(id, name, category, price, gstPercent, stock, serialNumber, "");
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }

    public String getCategory() { return category.get(); }
    public StringProperty categoryProperty() { return category; }

    public double getPrice() { return price.get(); }
    public DoubleProperty priceProperty() { return price; }

    public double getGstPercent() { return gstPercent.get(); }
    public DoubleProperty gstPercentProperty() { return gstPercent; }

    public int getStock() { return stock.get(); }
    public IntegerProperty stockProperty() { return stock; }

    public String getSerialNumber() { return serialNumber.get(); }
    public StringProperty serialNumberProperty() { return serialNumber; }

    public String getHsnSac() { return hsnSac.get(); }
    public StringProperty hsnSacProperty() { return hsnSac; }
    public void setHsnSac(String hsn) { this.hsnSac.set(hsn); }

    @Override
    public String toString() {
        return name.get();
    }
}
