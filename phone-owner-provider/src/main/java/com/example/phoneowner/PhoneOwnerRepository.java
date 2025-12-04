package com.example.phoneowner;

import io.quarkus.mongodb.panache.PanacheMongoRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class PhoneOwnerRepository implements PanacheMongoRepository<PhoneOwner> {

    public PhoneOwner findByPhoneNumber(String phoneNumber) {
        return find("phoneNumber", phoneNumber).firstResult();
    }
}


