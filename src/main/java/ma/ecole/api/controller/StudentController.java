package ma.ecole.api.controller;

import ma.ecole.api.dto.*;
import ma.ecole.api.repository.UserRepository;
import ma.ecole.api.service.StudentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/student")
public class StudentController {

    private final StudentService studentService;
    private final UserRepository userRepository;

    public StudentController(StudentService studentService, UserRepository userRepository) {
        this.studentService = studentService;
        this.userRepository = userRepository;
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

    @GetMapping("/assignments")
    public ResponseEntity<List<AssignmentResponse>> getAssignments(Authentication authentication) {
        return ResponseEntity.ok(studentService.getAssignments(getUserId(authentication)));
    }

    @GetMapping("/grades")
    public ResponseEntity<List<GradeResponse>> getGrades(Authentication authentication) {
        return ResponseEntity.ok(studentService.getGrades(getUserId(authentication)));
    }
}
