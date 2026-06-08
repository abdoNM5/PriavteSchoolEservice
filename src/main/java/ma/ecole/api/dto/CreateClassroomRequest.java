package ma.ecole.api.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateClassroomRequest {
    @NotBlank
    private String name;
    private String gradeLevel;
    private String capacity;
}
