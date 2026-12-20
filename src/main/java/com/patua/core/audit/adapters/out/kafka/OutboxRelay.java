package com.patua.core.audit.adapters.out.kafka;

import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "patua.outbox.enabled", havingValue = "true", matchIfMissing = true)
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);
    private static final String CORRELATION_HEADER = "X-Correlation-Id";

    private final JdbcTemplate jdbcTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final int batchSize;

    public OutboxRelay(
            JdbcTemplate jdbcTemplate,
            KafkaTemplate<String, String> kafkaTemplate,
            @Value("${patua.outbox.batch-size:50}") int batchSize) {
        this.jdbcTemplate = jdbcTemplate;
        this.kafkaTemplate = kafkaTemplate;
        this.batchSize = batchSize;
    }

    @Scheduled(fixedDelayString = "${patua.outbox.relay-interval-ms:5000}")
    public void publishPendingEvents() {
        List<OutboxRow> rows = jdbcTemplate.query(
                """
                SELECT id, topic, message_key, correlation_id, payload::text
                FROM outbox_events
                WHERE status = 'PENDING'
                ORDER BY created_at ASC
                LIMIT ?
                """,
                (rs, rowNum) -> new OutboxRow(
                        UUID.fromString(rs.getString("id")),
                        rs.getString("topic"),
                        rs.getString("message_key"),
                        rs.getString("correlation_id"),
                        rs.getString("payload")),
                batchSize);

        for (OutboxRow row : rows) {
            try {
                ProducerRecord<String, String> record =
                        new ProducerRecord<>(row.topic(), row.messageKey(), row.payload());
                record.headers().add(
                        CORRELATION_HEADER,
                        row.correlationId().getBytes(StandardCharsets.UTF_8));
                kafkaTemplate.send(record).get();
                jdbcTemplate.update(
                        """
                        UPDATE outbox_events
                        SET status = 'PUBLISHED', published_at = ?, last_error = NULL
                        WHERE id = ?
                        """,
                        Timestamp.from(Instant.now()),
                        row.id());
            } catch (Exception ex) {
                log.warn("Failed to publish outbox event {}", row.id(), ex);
                jdbcTemplate.update(
                        """
                        UPDATE outbox_events
                        SET attempts = attempts + 1, last_error = ?
                        WHERE id = ?
                        """,
                        ex.getMessage(),
                        row.id());
            }
        }
    }

    private record OutboxRow(
            UUID id,
            String topic,
            String messageKey,
            String correlationId,
            String payload) {
    }
}
