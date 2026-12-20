package com.patua.core.negotiation.adapters.out.persistence;

import java.time.Instant;
import java.util.List;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "channels")
@CompoundIndex(name = "idx_channels_members_updated", def = "{'memberIds': 1, 'updatedAt': -1}")
public record ChannelDocument(
        @Id ObjectId id,
        @Indexed String type,
        String name,
        String avatarUrl,
        List<ObjectId> memberIds,
        LastMessage lastMessage,
        Instant createdAt,
        Instant updatedAt) {

    public record LastMessage(String text, ObjectId senderId, Instant sentAt) {
    }
}
