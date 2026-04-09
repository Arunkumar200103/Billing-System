package com.billing.model;

public class Bank {
    private int id;
    private String name;
    private String branch;
    private String accountNo;
    private String ifsc;

    public Bank(int id, String name, String branch, String accountNo, String ifsc) {
        this.id = id;
        this.name = name;
        this.branch = branch;
        this.accountNo = accountNo;
        this.ifsc = ifsc;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getBranch() { return branch; }
    public void setBranch(String branch) { this.branch = branch; }
    public String getAccountNo() { return accountNo; }
    public void setAccountNo(String accountNo) { this.accountNo = accountNo; }
    public String getIfsc() { return ifsc; }
    public void setIfsc(String ifsc) { this.ifsc = ifsc; }

    @Override
    public String toString() {
        return name + " (" + accountNo + ")";
    }
}
