package ma.ecole.api.dto;

import ma.ecole.api.entity.ParentNotification.Kind;
import java.time.Instant;

public record NotificationResponse(Long id, Long studentId, Kind kind, String title, Instant deliveredAt) {
}
