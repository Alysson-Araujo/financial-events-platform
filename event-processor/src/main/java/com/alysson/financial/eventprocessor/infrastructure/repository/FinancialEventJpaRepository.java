package com.alysson.financial.eventprocessor.infrastructure.repository;
import com.alysson.financial.eventprocessor.infrastructure.persistence.entity.FinancialEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface FinancialEventJpaRepository
        extends JpaRepository<FinancialEventEntity, UUID> {
}