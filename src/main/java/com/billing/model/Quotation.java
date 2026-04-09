package com.billing.model;

import javafx.beans.property.*;

public class Quotation {
    private final StringProperty quoteNumber = new SimpleStringProperty();
    private final StringProperty clientName = new SimpleStringProperty();
    private final DoubleProperty total = new SimpleDoubleProperty();
    private final StringProperty date = new SimpleStringProperty();

    public Quotation(String number, String client, double amt, String dt) {
        this.quoteNumber.set(number);
        this.clientName.set(client);
        this.total.set(amt);
        this.date.set(dt);
    }

    public String getQuoteNumber() { return quoteNumber.get(); }
    public StringProperty quoteNumberProperty() { return quoteNumber; }

    public String getClientName() { return clientName.get(); }
    public StringProperty clientNameProperty() { return clientName; }

    public double getTotal() { return total.get(); }
    public DoubleProperty totalProperty() { return total; }

    public String getDate() { return date.get(); }
    public StringProperty dateProperty() { return date; }
}
