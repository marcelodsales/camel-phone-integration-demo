package com.example.phoneowner;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.inject.Inject;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class PhoneOwnerDataSeeder {

    @Inject
    PhoneOwnerRepository repository;

    @Inject
    ObjectMapper objectMapper;

    void onStart(@Observes StartupEvent event) {
        try (InputStream inputStream = Thread.currentThread().getContextClassLoader().getResourceAsStream("import.json")) {
            if (inputStream == null) {
                return;
            }
            List<PhoneOwner> owners = objectMapper.readValue(inputStream, new TypeReference<List<PhoneOwner>>() {});
            if (owners == null || owners.isEmpty()) {
                return;
            }
            repository.deleteAll();
            List<PhoneOwner> expanded = expandOwners(owners, 1000);
            repository.persist(expanded);
        } catch (IOException e) {
            throw new RuntimeException("Failed to seed phone owners from import.json", e);
        }
    }

    List<PhoneOwner> expandOwners(List<PhoneOwner> baseOwners, int targetSize) {
        List<PhoneOwner> result = new ArrayList<>(baseOwners);
        int baseSize = baseOwners.size();
        if (baseSize == 0 || targetSize <= baseSize) {
            return result;
        }
        int count = result.size();
        int suffixIndex = 0;
        while (count < targetSize) {
            PhoneOwner base = baseOwners.get(suffixIndex % baseSize);
            PhoneOwner copy = copyWithSuffix(base, suffixIndex + 1);
            result.add(copy);
            count++;
            suffixIndex++;
        }
        return result;
    }

    PhoneOwner copyWithSuffix(PhoneOwner base, int index) {
        PhoneOwner copy = new PhoneOwner();
        copy.firstName = base.firstName;
        copy.middleName = base.middleName;
        copy.lastName = base.lastName;
        copy.street = base.street;
        copy.number = base.number + "-" + index;
        copy.postalCode = base.postalCode;
        copy.city = base.city;
        copy.country = base.country;
        copy.phoneNumber = base.phoneNumber + String.format("%03d", index);
        copy.documentId = base.documentId + "-" + index;
        return copy;
    }
}


