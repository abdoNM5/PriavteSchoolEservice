package ma.ecole.api.material;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record MaterialSection(
        @NotBlank @Size(max = 100) String heading,
        @NotBlank @Size(max = 5000) String body) {
}
