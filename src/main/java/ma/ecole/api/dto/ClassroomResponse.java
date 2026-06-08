package ma.ecole.api.dto;

import lombok.Data;

@Data
public class ClassroomResponse {
    private Long id;
    private String name;
    private String gradeLevel;
    private String capacity;
}
