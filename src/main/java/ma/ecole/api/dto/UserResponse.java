package ma.ecole.api.dto;

import lombok.Data;
import ma.ecole.api.entity.Role;
import java.time.LocalDateTime;

@Data
public class UserResponse {
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;
    private LocalDateTime createdAt;
}
