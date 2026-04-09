package com.billing.model;

import javafx.beans.property.*;

public class Customer {
    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty contactName = new SimpleStringProperty();
    private final StringProperty phone = new SimpleStringProperty();
    private final StringProperty email = new SimpleStringProperty();
    private final StringProperty gstNumber = new SimpleStringProperty();
    private final StringProperty tin = new SimpleStringProperty();
    private final StringProperty pan = new SimpleStringProperty();
    private final StringProperty vatNo = new SimpleStringProperty();
    private final StringProperty address = new SimpleStringProperty();
    private final StringProperty city = new SimpleStringProperty();
    private final StringProperty state = new SimpleStringProperty();
    private final StringProperty pinCode = new SimpleStringProperty();
    private final StringProperty country = new SimpleStringProperty();
    private final StringProperty currency = new SimpleStringProperty();
    private final StringProperty privateDetails = new SimpleStringProperty();
    private final StringProperty otherDetails = new SimpleStringProperty();
    private final DoubleProperty openingBalance = new SimpleDoubleProperty();
    private final BooleanProperty sez = new SimpleBooleanProperty();
    private final BooleanProperty useAsVendor = new SimpleBooleanProperty();
    private final BooleanProperty shipToDifferentAddress = new SimpleBooleanProperty();

    // Minimal constructor (for legacy DB reads)
    public Customer(int id, String name, String phone, String address, String gstNumber) {
        this.id.set(id);
        this.name.set(name);
        this.phone.set(phone);
        this.address.set(address);
        this.gstNumber.set(gstNumber);
        this.country.set("India");
        this.currency.set("Indian rupee (INR)");
    }

    // Full constructor
    public Customer(int id, String name, String contactName, String phone, String email,
                    String gstNumber, String tin, String pan, String vatNo,
                    String address, String city, String state, String pinCode, String country,
                    String currency, String privateDetails, String otherDetails,
                    double openingBalance, boolean sez, boolean useAsVendor, boolean shipToDifferentAddress) {
        this.id.set(id);
        this.name.set(name);
        this.contactName.set(contactName);
        this.phone.set(phone);
        this.email.set(email);
        this.gstNumber.set(gstNumber);
        this.tin.set(tin);
        this.pan.set(pan);
        this.vatNo.set(vatNo);
        this.address.set(address);
        this.city.set(city);
        this.state.set(state);
        this.pinCode.set(pinCode);
        this.country.set(country);
        this.currency.set(currency);
        this.privateDetails.set(privateDetails);
        this.otherDetails.set(otherDetails);
        this.openingBalance.set(openingBalance);
        this.sez.set(sez);
        this.useAsVendor.set(useAsVendor);
        this.shipToDifferentAddress.set(shipToDifferentAddress);
    }

    public int getId() { return id.get(); }
    public IntegerProperty idProperty() { return id; }

    public String getName() { return name.get(); }
    public StringProperty nameProperty() { return name; }

    public String getContactName() { return contactName.get(); }
    public StringProperty contactNameProperty() { return contactName; }

    public String getPhone() { return phone.get(); }
    public StringProperty phoneProperty() { return phone; }

    public String getEmail() { return email.get(); }
    public StringProperty emailProperty() { return email; }

    public String getGstNumber() { return gstNumber.get(); }
    public StringProperty gstNumberProperty() { return gstNumber; }

    public String getTin() { return tin.get(); }
    public StringProperty tinProperty() { return tin; }

    public String getPan() { return pan.get(); }
    public StringProperty panProperty() { return pan; }

    public String getVatNo() { return vatNo.get(); }
    public StringProperty vatNoProperty() { return vatNo; }

    public String getAddress() { return address.get(); }
    public StringProperty addressProperty() { return address; }

    public String getCity() { return city.get(); }
    public StringProperty cityProperty() { return city; }

    public String getState() { return state.get(); }
    public StringProperty stateProperty() { return state; }

    public String getPinCode() { return pinCode.get(); }
    public StringProperty pinCodeProperty() { return pinCode; }

    public String getCountry() { return country.get(); }
    public StringProperty countryProperty() { return country; }

    public String getCurrency() { return currency.get(); }
    public StringProperty currencyProperty() { return currency; }

    public String getPrivateDetails() { return privateDetails.get(); }
    public StringProperty privateDetailsProperty() { return privateDetails; }

    public String getOtherDetails() { return otherDetails.get(); }
    public StringProperty otherDetailsProperty() { return otherDetails; }

    public double getOpeningBalance() { return openingBalance.get(); }
    public DoubleProperty openingBalanceProperty() { return openingBalance; }

    public boolean isSez() { return sez.get(); }
    public BooleanProperty sezProperty() { return sez; }

    public boolean isUseAsVendor() { return useAsVendor.get(); }
    public BooleanProperty useAsVendorProperty() { return useAsVendor; }

    public boolean isShipToDifferentAddress() { return shipToDifferentAddress.get(); }
    public BooleanProperty shipToDifferentAddressProperty() { return shipToDifferentAddress; }

    @Override
    public String toString() {
        return name.get();
    }
}
