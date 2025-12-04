package com.example.phonecharge;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@ApplicationScoped
public class PhoneCallRepository {

    @PersistenceContext
    EntityManager entityManager;

    public List<PhoneCall> findByPhoneNumber(String phoneNumber) {
        return entityManager.createQuery(
                        "select c from PhoneCall c where c.phoneNumber = :phoneNumber", PhoneCall.class)
                .setParameter("phoneNumber", phoneNumber)
                .getResultList();
    }

    public void save(PhoneCall call) {
        entityManager.persist(call);
    }
}

