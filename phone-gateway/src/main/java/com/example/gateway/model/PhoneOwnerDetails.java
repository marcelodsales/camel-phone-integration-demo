package com.example.gateway.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class PhoneOwnerDetails {

    public String fullName;

    public String address;

    public String city;

    public String country;

    public String phoneNumber;

    public String documentId;
}


