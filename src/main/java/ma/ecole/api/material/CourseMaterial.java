package ma.ecole.api.material;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

import java.time.Instant;
import java.util.List;

@Document("course_materials")
public record CourseMaterial(@Id Long courseId, List<MaterialSection> sections, Instant updatedAt) {
}
