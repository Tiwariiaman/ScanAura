package com.scanaura.queue.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import java.time.LocalDate;
import java.util.UUID;

@Repository
public class QueueCounterRepository {
    @PersistenceContext private EntityManager entityManager;
    public int nextToken(UUID businessId, LocalDate operatingDate) {
        Number result = (Number) entityManager.createNativeQuery(
                "INSERT INTO business_queue_counters (business_id, operating_date, last_token) " +
                "VALUES (:businessId, :operatingDate, 1) " +
                "ON CONFLICT (business_id, operating_date) DO UPDATE " +
                "SET last_token = business_queue_counters.last_token + 1 RETURNING last_token")
                .setParameter("businessId", businessId).setParameter("operatingDate", operatingDate)
                .getSingleResult();
        return result.intValue();
    }
}
