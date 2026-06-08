package ma.ecole.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateGradeRequest {
    @NotNull
    private Double score;
    @NotBlank
    private String subject;
    private String remarks;
}
