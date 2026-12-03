package ma.ecole.api.material;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

public record CourseMaterialRequest(
        @NotNull @Size(min = 1, max = 12) List<@NotNull @Valid MaterialSection> sections) {
}
