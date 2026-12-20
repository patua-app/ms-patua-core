package com.patua.core.negotiation.adapters.out.persistence;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.CompoundIndexes;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "messages")
@CompoundIndexes({
    @CompoundIndex(name = "idx_messages_channel_sent", def = "{'channelId': 1, 'sentAt': -1}"),
    @CompoundIndex(name = "idx_messages_sender_sent", def = "{'senderId': 1, 'sentAt': -1}"),
    @CompoundIndex(name = "idx_messages_channel_reply", def = "{'channelId': 1, 'replyTo': 1}")
})
public record MessageDocument(
        @Id ObjectId id,
        ObjectId channelId,
        ObjectId senderId,
        String text,
        List<Map<String, Object>> attachments,
        ObjectId replyTo,
        List<Map<String, Object>> reactions,
        Instant editedAt,
        Instant deletedAt,
        Instant sentAt) {
}
