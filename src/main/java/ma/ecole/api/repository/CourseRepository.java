package ma.ecole.api.repository;

import ma.ecole.api.entity.Course;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {
    List<Course> findByClassroomId(Long classroomId);
    boolean existsByIdAndClassroom_Id(Long courseId, Long classroomId);
    boolean existsByIdAndClassroom_Teachers_Id(Long courseId, Long teacherId);
}
