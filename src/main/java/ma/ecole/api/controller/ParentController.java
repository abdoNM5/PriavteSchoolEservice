package ma.ecole.api.controller;

import ma.ecole.api.dto.*;
import ma.ecole.api.repository.UserRepository;
import ma.ecole.api.service.ParentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/parent")
public class ParentController {

    private final ParentService parentService;
    private final UserRepository userRepository;

    public ParentController(ParentService parentService, UserRepository userRepository) {
        this.parentService = parentService;
        this.userRepository = userRepository;
    }

    private Long getUserId(Authentication auth) {
        return userRepository.findByEmail(auth.getName()).orElseThrow().getId();
    }

    @GetMapping("/children")
    public ResponseEntity<List<StudentResponse>> getChildren(Authentication authentication) {
        return ResponseEntity.ok(parentService.getChildren(getUserId(authentication)));
    }

    @GetMapping("/payments")
    public ResponseEntity<List<PaymentResponse>> getPayments(Authentication authentication) {
        return ResponseEntity.ok(parentService.getPayments(getUserId(authentication)));
    }

    @GetMapping("/children/{studentId}/grades")
    public List<GradeResponse> getChildGrades(@PathVariable Long studentId, Authentication authentication) {
        return parentService.getChildGrades(getUserId(authentication), studentId);
    }

    @GetMapping("/children/{studentId}/assignments")
    public List<AssignmentResponse> getChildAssignments(@PathVariable Long studentId, Authentication authentication) {
        return parentService.getChildAssignments(getUserId(authentication), studentId);
    }

    @GetMapping("/notifications")
    public List<NotificationResponse> getNotifications(Authentication authentication) {
        return parentService.getNotifications(getUserId(authentication));
    }
}
