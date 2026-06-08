package ma.ecole.api.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ParentResponse extends UserResponse {
    private String phoneNumber;
}
