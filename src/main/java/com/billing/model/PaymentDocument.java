package com.billing.model;

public class PaymentDocument {
    private int id;
    private String docNumber;
    private String clientName;
    private String type;
    private double amount;
    private String paymentMode;
    private String date;
    private double bankCharges;
    private String note;
    private String status;

    public PaymentDocument() {}

    public PaymentDocument(int id, String docNumber, String clientName, String type, double amount, 
                           String paymentMode, String date, double bankCharges, String note, String status) {
        this.id = id;
        this.docNumber = docNumber;
        this.clientName = clientName;
        this.type = type;
        this.amount = amount;
        this.paymentMode = paymentMode;
        this.date = date;
        this.bankCharges = bankCharges;
        this.note = note;
        this.status = status;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getDocNumber() { return docNumber; }
    public void setDocNumber(String docNumber) { this.docNumber = docNumber; }

    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public double getBankCharges() { return bankCharges; }
    public void setBankCharges(double bankCharges) { this.bankCharges = bankCharges; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
