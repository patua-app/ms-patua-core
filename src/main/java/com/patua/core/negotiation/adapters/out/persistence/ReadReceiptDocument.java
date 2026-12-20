package com.patua.core.negotiation.adapters.out.persistence;

import java.time.Instant;
import org.bson.types.ObjectId;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "readReceipts")
@CompoundIndex(name = "idx_read_receipts_channel_user", def = "{'channelId': 1, 'userId': 1}", unique = true)
public record ReadReceiptDocument(
        @Id ObjectId id,
        ObjectId channelId,
        ObjectId userId,
        ObjectId lastReadMessageId,
        Instant lastReadAt) {
}
