package ma.ecole.api.notification;

import ma.ecole.api.entity.ParentNotification.Kind;
import java.time.Instant;
import java.util.UUID;

public record SchoolNotificationEvent(UUID id, Long parentId, Long studentId, Kind kind,
                                      String title, Instant occurredAt) {
}
