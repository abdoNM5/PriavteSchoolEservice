package ma.ecole.api.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class StudentResponse extends UserResponse {
    private String studentNumber;
    private Long classroomId;
    private String classroomName;
}
