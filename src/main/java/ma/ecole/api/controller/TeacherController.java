package ma.ecole.api.controller;

import jakarta.validation.Valid;
import ma.ecole.api.dto.*;
import ma.ecole.api.material.CourseMaterial;
import ma.ecole.api.material.CourseMaterialRequest;
import ma.ecole.api.service.CourseMaterialService;
import ma.ecole.api.service.TeacherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ma.ecole.api.repository.UserRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/teacher")
public class TeacherController {

    private final TeacherService teacherService;
    private final UserRepository userRepository;
    private final CourseMaterialService materialService;

    public TeacherController(TeacherService teacherService, UserRepository userRepository,
                             CourseMaterialService materialService) {
        this.teacherService = teacherService;
        this.userRepository = userRepository;
        this.materialService = materialService;
    }

    private Long getUserId(Authentication auth) {
        return userRepository.findByEmail(auth.getName()).orElseThrow().getId();
    }

    @GetMapping("/classrooms")
    public List<ClassroomResponse> getClassrooms(Authentication authentication) {
        return teacherService.getClassrooms(getUserId(authentication));
    }

    @GetMapping("/classrooms/{classroomId}/students")
    public List<StudentSummary> getClassroomStudents(@PathVariable Long classroomId, Authentication authentication) {
        return teacherService.getClassroomStudents(getUserId(authentication), classroomId);
    }

    @PostMapping("/courses")
    public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CreateCourseRequest request, Authentication authentication) {
        return ResponseEntity.ok(teacherService.createCourse(getUserId(authentication), request));
    }

    @GetMapping("/classrooms/{classroomId}/courses")
    public List<CourseResponse> getClassroomCourses(@PathVariable Long classroomId, Authentication authentication) {
        return teacherService.getClassroomCourses(getUserId(authentication), classroomId);
    }

    @GetMapping("/courses/{courseId}/material")
    public CourseMaterial getCourseMaterial(@PathVariable Long courseId, Authentication authentication) {
        return materialService.getForTeacher(getUserId(authentication), courseId);
    }

    @PutMapping("/courses/{courseId}/material")
    public CourseMaterial publishCourseMaterial(@PathVariable Long courseId,
                                                 @Valid @RequestBody CourseMaterialRequest request,
                                                 Authentication authentication) {
        return materialService.publish(getUserId(authentication), courseId, request);
    }

    @PostMapping("/classrooms/{classroomId}/assignments")
    public ResponseEntity<AssignmentResponse> createAssignment(@PathVariable Long classroomId, @Valid @RequestBody CreateAssignmentRequest request, Authentication authentication) {
        return ResponseEntity.ok(teacherService.createAssignment(getUserId(authentication), request, classroomId));
    }

    @PostMapping("/classrooms/{classroomId}/announcements")
    public ResponseEntity<AnnouncementResponse> createAnnouncement(@PathVariable Long classroomId, @Valid @RequestBody CreateAnnouncementRequest request, Authentication authentication) {
        return ResponseEntity.ok(teacherService.createAnnouncement(getUserId(authentication), request, classroomId));
    }

    @PostMapping("/students/{studentId}/grades")
    public ResponseEntity<GradeResponse> assignGrade(@PathVariable Long studentId, @Valid @RequestBody CreateGradeRequest request, Authentication authentication) {
        return ResponseEntity.ok(teacherService.assignGrade(getUserId(authentication), studentId, request));
    }
}
