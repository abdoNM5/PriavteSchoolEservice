package ma.ecole.api.service;

import ma.ecole.api.dto.NotificationResponse;
import ma.ecole.api.entity.ParentNotification;
import ma.ecole.api.entity.ParentNotification.Kind;
import ma.ecole.api.entity.Student;
import ma.ecole.api.repository.ParentNotificationRepository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {
    private final ParentNotificationRepository notifications;

    public NotificationService(ParentNotificationRepository notifications) {
        this.notifications = notifications;
    }

    @Transactional(propagation = Propagation.MANDATORY)
    public void queueForParent(Student student, Kind kind, String title) {
        if (student.getParent() != null) {
            notifications.save(new ParentNotification(student, kind, title));
        }
    }

    @Transactional
    public int deliverPending() {
        return notifications.deliverPending(Instant.now());
    }

    @Transactional(readOnly = true)
    public List<NotificationResponse> getInbox(Long parentId) {
        return notifications.findInbox(parentId, PageRequest.of(0, 50));
    }
}
