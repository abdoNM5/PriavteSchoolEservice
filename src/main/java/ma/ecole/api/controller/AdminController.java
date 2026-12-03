package ma.ecole.api.controller;

import jakarta.validation.Valid;
import ma.ecole.api.dto.*;
import ma.ecole.api.service.AdminService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/admin")
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @PostMapping("/admins")
    public ResponseEntity<AdminResponse> createAdmin(@Valid @RequestBody CreateAdminRequest request) {
        return ResponseEntity.ok(adminService.createAdmin(request));
    }

    @PostMapping("/students")
    public ResponseEntity<StudentResponse> createStudent(@Valid @RequestBody CreateStudentRequest request) {
        return ResponseEntity.ok(adminService.createStudent(request));
    }

    @PostMapping("/teachers")
    public ResponseEntity<TeacherResponse> createTeacher(@Valid @RequestBody CreateTeacherRequest request) {
        return ResponseEntity.ok(adminService.createTeacher(request));
    }

    @PostMapping("/parents")
    public ResponseEntity<ParentResponse> createParent(@Valid @RequestBody CreateParentRequest request) {
        return ResponseEntity.ok(adminService.createParent(request));
    }

    @PostMapping("/classrooms")
    public ResponseEntity<ClassroomResponse> createClassroom(@Valid @RequestBody CreateClassroomRequest request) {
        return ResponseEntity.ok(adminService.createClassroom(request));
    }

    @PostMapping("/classrooms/{classroomId}/teachers/{teacherId}")
    public ResponseEntity<Void> assignTeacherToClassroom(@PathVariable Long classroomId, @PathVariable Long teacherId) {
        adminService.assignTeacherToClassroom(classroomId, teacherId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/students/{studentId}/classroom/{classroomId}")
    public ResponseEntity<Void> assignStudentToClassroom(@PathVariable Long studentId, @PathVariable Long classroomId) {
        adminService.assignStudentToClassroom(studentId, classroomId);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/students/{studentId}/parent/{parentId}")
    public ResponseEntity<Void> attachStudentToParent(@PathVariable Long studentId, @PathVariable Long parentId) {
        adminService.attachStudentToParent(studentId, parentId);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/stats")
    public ResponseEntity<AdminStatsResponse> getDashboardStats() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> recordPayment(@Valid @RequestBody PaymentRequest request) {
        return ResponseEntity.ok(adminService.recordPayment(request));
    }

    @GetMapping("/students")
    public ResponseEntity<java.util.List<StudentResponse>> getAllStudents() {
        return ResponseEntity.ok(adminService.getAllStudents());
    }

    @GetMapping("/teachers")
    public ResponseEntity<java.util.List<TeacherResponse>> getAllTeachers() {
        return ResponseEntity.ok(adminService.getAllTeachers());
    }

    @GetMapping("/parents")
    public ResponseEntity<java.util.List<ParentResponse>> getAllParents() {
        return ResponseEntity.ok(adminService.getAllParents());
    }

    @GetMapping("/classrooms")
    public ResponseEntity<java.util.List<ClassroomResponse>> getAllClassrooms() {
        return ResponseEntity.ok(adminService.getAllClassrooms());
    }
}
