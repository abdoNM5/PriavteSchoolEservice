package ma.ecole.api.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class CourseResponse {
    private Long id;
    private String title;
    private String description;
    private String fileUrl;
    private Long teacherId;
    private String teacherName;
    private Long classroomId;
    private LocalDateTime createdAt;
}
