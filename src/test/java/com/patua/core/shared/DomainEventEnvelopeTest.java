package com.patua.core.shared;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.patua.core.shared.events.DomainEventEnvelope;
import com.patua.core.shared.events.KafkaTopics;
import org.junit.jupiter.api.Test;

class DomainEventEnvelopeTest {

    @Test
    void createsValidEnvelope() {
        DomainEventEnvelope<String> envelope = DomainEventEnvelope.of(
                KafkaTopics.DOCUMENT_UPLOADED, 1, "corr-123", "ms-patua-core", "ok");
        assertNotNull(envelope.eventId());
        assertNotNull(envelope.occurredAt());
        assertEquals("document.uploaded", envelope.eventType());
        assertEquals("corr-123", envelope.correlationId());
    }

    @Test
    void rejectsBlankCorrelationId() {
        assertThrows(
                IllegalArgumentException.class,
                () -> DomainEventEnvelope.of(KafkaTopics.AUDIT_ACTION_RECORDED, 1, " ", "ms-patua-core", "x"));
    }
}
