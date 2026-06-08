package ma.ecole.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateCourseRequest {
    @NotBlank(message = "Title is required")
    private String title;

    private String description;

    private String fileUrl;

    @NotNull(message = "Classroom ID is required")
    private Long classroomId;
}
