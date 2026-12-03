package ma.ecole.api.controller;

import ma.ecole.api.dto.*;
import ma.ecole.api.material.CourseMaterial;
import ma.ecole.api.repository.UserRepository;
import ma.ecole.api.service.StudentService;
import ma.ecole.api.service.CourseMaterialService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student")
public class StudentController {

    private final StudentService studentService;
    private final UserRepository userRepository;
    private final CourseMaterialService materialService;

    public StudentController(StudentService studentService, UserRepository userRepository,
                             CourseMaterialService materialService) {
        this.studentService = studentService;
        this.userRepository = userRepository;
        this.materialService = materialService;
    }

    private Long getUserId(Authentication auth) {
        return userRepository.findByEmail(auth.getName()).orElseThrow().getId();
    }

    @GetMapping("/courses")
    public ResponseEntity<List<CourseResponse>> getCourses(Authentication authentication) {
        return ResponseEntity.ok(studentService.getCourses(getUserId(authentication)));
    }

    @GetMapping("/announcements")
    public ResponseEntity<List<AnnouncementResponse>> getAnnouncements(Authentication authentication) {
        return ResponseEntity.ok(studentService.getAnnouncements(getUserId(authentication)));
    }

    @GetMapping("/courses/{courseId}/material")
    public CourseMaterial getCourseMaterial(@PathVariable Long courseId, Authentication authentication) {
        return materialService.getForStudent(getUserId(authentication), courseId);
    }

    @GetMapping("/assignments")
    public ResponseEntity<List<AssignmentResponse>> getAssignments(Authentication authentication) {
        return ResponseEntity.ok(studentService.getAssignments(getUserId(authentication)));
    }

    @GetMapping("/grades")
    public ResponseEntity<List<GradeResponse>> getGrades(Authentication authentication) {
        return ResponseEntity.ok(studentService.getGrades(getUserId(authentication)));
    }
}
