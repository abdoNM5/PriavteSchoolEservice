package ma.ecole.api.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AnnouncementResponse {
    private Long id;
    private String title;
    private String content;
    private Long authorId;
    private String authorName;
    private Long classroomId;
    private LocalDateTime createdAt;
}
