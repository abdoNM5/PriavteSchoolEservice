package ma.ecole.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.ecole.api.dto.NotificationResponse;
import ma.ecole.api.entity.NotificationOutbox;
import ma.ecole.api.entity.ParentNotification.Kind;
import ma.ecole.api.entity.Student;
import ma.ecole.api.notification.SchoolNotificationEvent;
import ma.ecole.api.repository.NotificationOutboxRepository;
import ma.ecole.api.repository.ParentNotificationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.UUID;

@Service
public class NotificationService {
    private final NotificationOutboxRepository outbox;
    private final ParentNotificationRepository inbox;
    private final JdbcTemplate jdbc;
    private final ObjectMapper json;

    public NotificationService(NotificationOutboxRepository outbox, ParentNotificationRepository inbox,
                               JdbcTemplate jdbc, ObjectMapper json) {
        this.outbox = outbox;
        this.inbox = inbox;
        this.jdbc = jdbc;
        this.json = json;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void queueForParent(Student student, Kind kind, String title) {
        if (student.getParent() == null) {
            return;
        }
        var event = new SchoolNotificationEvent(UUID.randomUUID(), student.getParent().getId(), student.getId(),
                kind, title, Instant.now());
        try {
            outbox.save(new NotificationOutbox(event.id(), event.parentId().toString(),
                    json.writeValueAsString(event), event.occurredAt()));
        } catch (JsonProcessingException ex) {
            throw new IllegalStateException("Cannot encode the school notification", ex);
        }
    }

    public void receive(SchoolNotificationEvent event) {
        // A replay of the same Kafka event preserves the original inbox entry.
        jdbc.update("""
                insert into parent_notifications (event_id, parent_id, student_id, kind, title, delivered_at)
                values (?, ?, ?, ?, ?, ?)
                on conflict do nothing
                """, event.id(), event.parentId(), event.studentId(), event.kind().name(), event.title(),
                OffsetDateTime.now(ZoneOffset.UTC));
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getInbox(Long parentId) {
        return inbox.findInbox(parentId, PageRequest.of(0, 50));
    }
}
