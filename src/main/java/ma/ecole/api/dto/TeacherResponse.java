package ma.ecole.api.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class TeacherResponse extends UserResponse {
    private String subjectSpecialty;
}
