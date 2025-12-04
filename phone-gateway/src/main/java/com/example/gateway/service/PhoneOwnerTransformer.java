package com.example.gateway.service;

import com.example.gateway.model.ExternalPhoneOwner;
import com.example.gateway.model.PhoneOwnerDetails;
import jakarta.enterprise.context.ApplicationScoped;
import org.apache.camel.Exchange;

@ApplicationScoped
public class PhoneOwnerTransformer {

    public void transform(Exchange exchange) {
        ExternalPhoneOwner external = exchange.getMessage().getBody(ExternalPhoneOwner.class);
        PhoneOwnerDetails canonical = new PhoneOwnerDetails();
        
        canonical.fullName = buildFullName(external.firstName, external.middleName, external.lastName);
        canonical.address = buildAddress(external.street, external.number, external.postalCode);
        canonical.city = external.city;
        canonical.country = external.country;
        canonical.phoneNumber = external.phoneNumber;
        canonical.documentId = external.documentId;
        
        exchange.getMessage().setBody(canonical);
    }

    private String buildFullName(String firstName, String middleName, String lastName) {
        StringBuilder name = new StringBuilder();
        if (firstName != null && !firstName.isBlank()) {
            name.append(firstName);
        }
        if (middleName != null && !middleName.isBlank()) {
            if (name.length() > 0) name.append(" ");
            name.append(middleName);
        }
        if (lastName != null && !lastName.isBlank()) {
            if (name.length() > 0) name.append(" ");
            name.append(lastName);
        }
        return name.toString();
    }

    private String buildAddress(String street, String number, String postalCode) {
        StringBuilder address = new StringBuilder();
        if (street != null && !street.isBlank()) {
            address.append(street);
        }
        if (number != null && !number.isBlank()) {
            if (address.length() > 0) address.append(", ");
            address.append(number);
        }
        if (postalCode != null && !postalCode.isBlank()) {
            if (address.length() > 0) address.append(", ");
            address.append(postalCode);
        }
        return address.toString();
    }
}


