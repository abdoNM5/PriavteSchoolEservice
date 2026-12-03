package ma.ecole.api.repository;

import ma.ecole.api.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    List<Student> findByClassroomIdOrderByLastNameAscFirstNameAsc(Long classroomId);
    Optional<Student> findByIdAndParentId(Long studentId, Long parentId);
}
