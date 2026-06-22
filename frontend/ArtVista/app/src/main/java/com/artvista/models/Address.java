package com.artvista.models;

import java.io.Serializable;

public class Address implements Serializable {
    private String id;
    private String name;
    private String street;
    private String city;
    private String state;
    private String postalCode;
    private String phone;

    public Address() {
    }

    public Address(String id, String name, String street, String city, String state, String postalCode, String phone) {
        this.id = id;
        this.name = name;
        this.street = street;
        this.city = city;
        this.state = state;
        this.postalCode = postalCode;
        this.phone = phone;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getStreet() { return street; }
    public void setStreet(String street) { this.street = street; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getPostalCode() { return postalCode; }
    public void setPostalCode(String postalCode) { this.postalCode = postalCode; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getFullAddress() {
        return street + ", " + city + ", " + state + " - " + postalCode;
    }
}
