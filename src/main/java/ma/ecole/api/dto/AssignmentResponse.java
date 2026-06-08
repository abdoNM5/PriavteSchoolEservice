package ma.ecole.api.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class AssignmentResponse {
    private Long id;
    private String title;
    private String description;
    private LocalDateTime dueDate;
    private Long teacherId;
    private String teacherName;
    private Long classroomId;
    private LocalDateTime createdAt;
}
