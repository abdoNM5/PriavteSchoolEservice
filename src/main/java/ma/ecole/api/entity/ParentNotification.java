package ma.ecole.api.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "parent_notifications", indexes = {
        @Index(name = "idx_notification_dispatch", columnList = "delivered_at, queued_at"),
        @Index(name = "idx_notification_inbox", columnList = "parent_id, delivered_at, id")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ParentNotification {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "parent_id", nullable = false)
    private Parent parent;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Kind kind;

    @Column(nullable = false, length = 255)
    private String title;

    @Column(name = "queued_at", nullable = false)
    private Instant queuedAt;

    @Column(name = "delivered_at")
    private Instant deliveredAt;

    public ParentNotification(Student student, Kind kind, String title) {
        this.parent = student.getParent();
        this.student = student;
        this.kind = kind;
        this.title = title;
        this.queuedAt = Instant.now();
    }

    public enum Kind {
        GRADE_POSTED, ASSIGNMENT_POSTED
    }
}
