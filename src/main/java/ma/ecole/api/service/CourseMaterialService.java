package ma.ecole.api.service;

import ma.ecole.api.exception.ResourceNotFoundException;
import ma.ecole.api.material.CourseMaterial;
import ma.ecole.api.material.CourseMaterialRepository;
import ma.ecole.api.material.CourseMaterialRequest;
import ma.ecole.api.repository.CourseRepository;
import ma.ecole.api.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class CourseMaterialService {
    private final CourseRepository courses;
    private final StudentRepository students;
    private final CourseMaterialRepository materials;

    public CourseMaterialService(CourseRepository courses, StudentRepository students, CourseMaterialRepository materials) {
        this.courses = courses;
        this.students = students;
        this.materials = materials;
    }

    @Transactional(readOnly = true)
    public CourseMaterial publish(Long teacherId, Long courseId, CourseMaterialRequest request) {
        requireTeacherAccess(teacherId, courseId);
        return materials.save(new CourseMaterial(courseId, List.copyOf(request.sections()), Instant.now()));
    }

    @Transactional(readOnly = true)
    public CourseMaterial getForTeacher(Long teacherId, Long courseId) {
        requireTeacherAccess(teacherId, courseId);
        return requireMaterial(courseId);
    }

    @Transactional(readOnly = true)
    public CourseMaterial getForStudent(Long studentId, Long courseId) {
        var student = students.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (student.getClassroom() == null ||
                !courses.existsByIdAndClassroom_Id(courseId, student.getClassroom().getId())) {
            throw new ResourceNotFoundException("Course not found");
        }
        return requireMaterial(courseId);
    }

    private void requireTeacherAccess(Long teacherId, Long courseId) {
        if (!courses.existsByIdAndClassroom_Teachers_Id(courseId, teacherId)) {
            throw new ResourceNotFoundException("Course not found");
        }
    }

    private CourseMaterial requireMaterial(Long courseId) {
        return materials.findById(courseId)
                .orElseThrow(() -> new ResourceNotFoundException("Course materials have not been published"));
    }
}
