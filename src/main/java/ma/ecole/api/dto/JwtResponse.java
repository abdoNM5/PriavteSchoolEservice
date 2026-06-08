package ma.ecole.api.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import ma.ecole.api.entity.Role;

@Data
@AllArgsConstructor
public class JwtResponse {
    private String token;
    private String type = "Bearer";
    private Long id;
    private String email;
    private String firstName;
    private String lastName;
    private Role role;

    public JwtResponse(String token, Long id, String email, String firstName, String lastName, Role role) {
        this.token = token;
        this.id = id;
        this.email = email;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
    }
}
