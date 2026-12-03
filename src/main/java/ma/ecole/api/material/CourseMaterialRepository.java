package ma.ecole.api.material;

import org.springframework.data.mongodb.repository.MongoRepository;

public interface CourseMaterialRepository extends MongoRepository<CourseMaterial, Long> {
}
