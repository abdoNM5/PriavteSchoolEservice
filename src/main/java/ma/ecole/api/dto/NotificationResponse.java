package ma.ecole.api.dto;

import ma.ecole.api.entity.ParentNotification.Kind;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(UUID id, Long studentId, Kind kind, String title, Instant deliveredAt) {
}
