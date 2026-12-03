package ma.ecole.api.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_outbox", indexes =
        @Index(name = "idx_outbox_pending", columnList = "published_at, created_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class NotificationOutbox {
    @Id
    private UUID id;

    @Column(nullable = false)
    private String recipientKey;

    @Column(nullable = false, columnDefinition = "text")
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "published_at")
    private Instant publishedAt;

    public NotificationOutbox(UUID id, String recipientKey, String payload, Instant createdAt) {
        this.id = id;
        this.recipientKey = recipientKey;
        this.payload = payload;
        this.createdAt = createdAt;
    }
}
