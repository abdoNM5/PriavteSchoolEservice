package ma.ecole.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CreateClassroomRequest {
    @NotBlank
    @Size(max = 100)
    private String name;
    @NotBlank
    @Size(max = 50)
    private String gradeLevel;
    @Pattern(regexp = "[1-9][0-9]{0,8}", message = "Capacity must be a positive whole number")
    private String capacity;
}
