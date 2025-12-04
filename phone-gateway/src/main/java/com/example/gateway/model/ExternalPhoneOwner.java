package com.example.gateway.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ExternalPhoneOwner {

    public String firstName;
    public String middleName;
    public String lastName;
    public String street;
    public String number;
    public String postalCode;
    public String city;
    public String country;
    public String phoneNumber;
    public String documentId;
}


