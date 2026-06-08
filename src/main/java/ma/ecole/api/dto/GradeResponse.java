package ma.ecole.api.dto;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class GradeResponse {
    private Long id;
    private Double score;
    private String subject;
    private String remarks;
    private Long studentId;
    private String studentName;
    private Long teacherId;
    private String teacherName;
    private LocalDateTime createdAt;
}
