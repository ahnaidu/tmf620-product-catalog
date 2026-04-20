package com.example.tmf620.catalog.persistence.repository;

import com.example.tmf620.catalog.persistence.entity.EventSubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface EventSubscriptionRepository extends JpaRepository<EventSubscriptionEntity, UUID> {
}
