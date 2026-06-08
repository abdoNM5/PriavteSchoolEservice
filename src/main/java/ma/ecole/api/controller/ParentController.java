package ma.ecole.api.controller;

import ma.ecole.api.dto.*;
import ma.ecole.api.repository.UserRepository;
import ma.ecole.api.service.ParentService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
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
}
