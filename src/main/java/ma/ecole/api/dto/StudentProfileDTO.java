package ma.ecole.api.dto;

import lombok.Data;

@Data
public class StudentProfileDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private String studentNumber;
    private String classroomName;
    private String parentName;
}
