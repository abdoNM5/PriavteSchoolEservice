package ma.ecole.api.service;

import ma.ecole.api.dto.*;
import ma.ecole.api.entity.*;
import ma.ecole.api.exception.ResourceNotFoundException;
import ma.ecole.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ParentService {
    private final ParentRepository parentRepository;
    private final PaymentRepository paymentRepository;
    private final StudentRepository studentRepository;
    private final StudentService studentService;
    private final NotificationService notificationService;

    public ParentService(ParentRepository parentRepository, PaymentRepository paymentRepository,
                         StudentRepository studentRepository, StudentService studentService,
                         NotificationService notificationService) {
        this.parentRepository = parentRepository;
        this.paymentRepository = paymentRepository;
        this.studentRepository = studentRepository;
        this.studentService = studentService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public List<StudentResponse> getChildren(Long parentId) {
        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));
        return parent.getChildren().stream()
                .map(this::mapToStudentResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<PaymentResponse> getPayments(Long parentId) {
        return paymentRepository.findByParentId(parentId).stream()
                .map(PaymentResponse::from)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<GradeResponse> getChildGrades(Long parentId, Long studentId) {
        return studentService.getGrades(findChild(parentId, studentId).getId());
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> getChildAssignments(Long parentId, Long studentId) {
        return studentService.getAssignments(findChild(parentId, studentId).getId());
    }

    public List<NotificationResponse> getNotifications(Long parentId) {
        return notificationService.getInbox(parentId);
    }

    private Student findChild(Long parentId, Long studentId) {
        return studentRepository.findByIdAndParentId(studentId, parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Child not found"));
    }

    private StudentResponse mapToStudentResponse(Student student) {
        StudentResponse res = new StudentResponse();
        res.setId(student.getId());
        res.setEmail(student.getEmail());
        res.setFirstName(student.getFirstName());
        res.setLastName(student.getLastName());
        res.setRole(student.getRole());
        res.setCreatedAt(student.getCreatedAt());
        res.setStudentNumber(student.getStudentNumber());
        if (student.getClassroom() != null) {
            res.setClassroomId(student.getClassroom().getId());
            res.setClassroomName(student.getClassroom().getName());
        }
        return res;
    }

}
