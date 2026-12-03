package ma.ecole.api.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "parent_notifications", indexes =
        @Index(name = "idx_inbox_parent", columnList = "parent_id, delivered_at"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParentNotification {
    @Id
    @Column(name = "event_id")
    private UUID eventId;

    @Column(name = "parent_id", nullable = false)
    private Long parentId;

    @Column(name = "student_id", nullable = false)
    private Long studentId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Kind kind;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "delivered_at", nullable = false)
    private Instant deliveredAt;

    public enum Kind {
        GRADE_POSTED, ASSIGNMENT_POSTED
    }
}
