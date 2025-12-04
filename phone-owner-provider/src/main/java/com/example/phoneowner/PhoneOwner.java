package com.example.phoneowner;

import io.quarkus.mongodb.panache.PanacheMongoEntity;

public class PhoneOwner extends PanacheMongoEntity {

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


