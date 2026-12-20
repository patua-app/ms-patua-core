package com.patua.core.negotiation.adapters.out.persistence;

import java.time.Instant;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "users")
public record ChatUserDocument(
        @Id ObjectId id,
        @Indexed(unique = true) String username,
        String displayName,
        String avatarUrl,
        @Indexed String status,
        Instant lastSeenAt,
        Instant createdAt) {
}
