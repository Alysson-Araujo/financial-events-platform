package com.alysson.financial.eventprocessor.infrastructure.mapper;

import com.fasterxml.jackson.core.type.TypeReference;
import com.alysson.financial.eventprocessor.domain.model.FinancialEvent;
import com.alysson.financial.eventprocessor.infrastructure.persistence.entity.FinancialEventEntity;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.mapstruct.Mapper;

import java.util.Map;


@Mapper(componentModel = "spring")
public abstract class FinancialEventMapper {

    private final ObjectMapper objectMapper = new ObjectMapper();

    public abstract FinancialEventEntity toEntity(FinancialEvent domain);

    public abstract FinancialEvent toDomain(FinancialEventEntity entity);

    protected Map<String, Object> map(String payload) {
        try {
            return payload == null
                    ? null
                    : objectMapper.readValue(payload, new TypeReference<>() {});
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid JSON payload", e);
        }
    }

    protected String map(Map<String, Object> payload) {
        try {
            return payload == null
                    ? null
                    : objectMapper.writeValueAsString(payload);
        } catch (Exception e) {
            throw new IllegalArgumentException("Error serializing payload", e);
        }
    }
}