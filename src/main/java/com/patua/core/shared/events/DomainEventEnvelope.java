package com.patua.core.shared.events;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public record DomainEventEnvelope<T>(
        UUID eventId,
        String eventType,
        int schemaVersion,
        Instant occurredAt,
        String correlationId,
        String producer,
        T payload) {

    public DomainEventEnvelope {
        Objects.requireNonNull(eventId, "eventId is required");
        if (eventType == null || eventType.isBlank()) {
            throw new IllegalArgumentException("eventType is required");
        }
        if (schemaVersion < 1) {
            throw new IllegalArgumentException("schemaVersion must be >= 1");
        }
        Objects.requireNonNull(occurredAt, "occurredAt is required");
        if (correlationId == null || correlationId.isBlank()) {
            throw new IllegalArgumentException("correlationId is required");
        }
        if (producer == null || producer.isBlank()) {
            throw new IllegalArgumentException("producer is required");
        }
    }

    public static <T> DomainEventEnvelope<T> of(
            String eventType,
            int schemaVersion,
            String correlationId,
            String producer,
            T payload) {
        return new DomainEventEnvelope<>(
                UUID.randomUUID(),
                eventType,
                schemaVersion,
                Instant.now(),
                correlationId,
                producer,
                payload);
    }
}
