package ma.ecole.api.service;

import ma.ecole.api.dto.*;
import ma.ecole.api.entity.*;
import ma.ecole.api.exception.ResourceNotFoundException;
import ma.ecole.api.repository.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final ParentRepository parentRepository;
    private final ClassroomRepository classroomRepository;
    private final PaymentRepository paymentRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository, StudentRepository studentRepository,
                        TeacherRepository teacherRepository, ParentRepository parentRepository,
                        ClassroomRepository classroomRepository, PaymentRepository paymentRepository,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.studentRepository = studentRepository;
        this.teacherRepository = teacherRepository;
        this.parentRepository = parentRepository;
        this.classroomRepository = classroomRepository;
        this.paymentRepository = paymentRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private void checkEmailUnique(String email) {
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists: " + email);
        }
    }

    @Transactional
    public AdminResponse createAdmin(CreateAdminRequest request) {
        checkEmailUnique(request.getEmail());
        User user = new User();
        user.setEmail(request.getEmail());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setFirstName(request.getFirstName());
        user.setLastName(request.getLastName());
        user.setRole(Role.ADMIN);
        
        user = userRepository.save(user);
        return mapToAdminResponse(user);
    }

    @Transactional
    public StudentResponse createStudent(CreateStudentRequest request) {
        checkEmailUnique(request.getEmail());
        Student student = new Student();
        student.setEmail(request.getEmail());
        student.setPassword(passwordEncoder.encode(request.getPassword()));
        student.setFirstName(request.getFirstName());
        student.setLastName(request.getLastName());
        student.setRole(Role.STUDENT);
        student.setStudentNumber(request.getStudentNumber());
        
        if (request.getClassroomId() != null) {
            Classroom classroom = classroomRepository.findById(request.getClassroomId())
                    .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
            student.setClassroom(classroom);
        }
        
        if (request.getParentId() != null) {
            Parent parent = parentRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));
            student.setParent(parent);
        }

        student = studentRepository.save(student);
        return mapToStudentResponse(student);
    }

    @Transactional
    public TeacherResponse createTeacher(CreateTeacherRequest request) {
        checkEmailUnique(request.getEmail());
        Teacher teacher = new Teacher();
        teacher.setEmail(request.getEmail());
        teacher.setPassword(passwordEncoder.encode(request.getPassword()));
        teacher.setFirstName(request.getFirstName());
        teacher.setLastName(request.getLastName());
        teacher.setRole(Role.TEACHER);
        teacher.setSubjectSpecialty(request.getSubjectSpecialty());
        
        teacher = teacherRepository.save(teacher);
        return mapToTeacherResponse(teacher);
    }

    @Transactional
    public ParentResponse createParent(CreateParentRequest request) {
        checkEmailUnique(request.getEmail());
        Parent parent = new Parent();
        parent.setEmail(request.getEmail());
        parent.setPassword(passwordEncoder.encode(request.getPassword()));
        parent.setFirstName(request.getFirstName());
        parent.setLastName(request.getLastName());
        parent.setRole(Role.PARENT);
        parent.setPhoneNumber(request.getPhoneNumber());
        
        parent = parentRepository.save(parent);
        return mapToParentResponse(parent);
    }

    @Transactional
    public ClassroomResponse createClassroom(CreateClassroomRequest request) {
        Classroom classroom = new Classroom();
        classroom.setName(request.getName());
        classroom.setLevel(request.getGradeLevel());
        if (request.getCapacity() != null) {
            classroom.setCapacity(Integer.parseInt(request.getCapacity()));
        }
        classroom = classroomRepository.save(classroom);
        
        ClassroomResponse res = new ClassroomResponse();
        res.setId(classroom.getId());
        res.setName(classroom.getName());
        res.setGradeLevel(classroom.getLevel());
        if (classroom.getCapacity() != null) {
            res.setCapacity(String.valueOf(classroom.getCapacity()));
        }
        return res;
    }

    @Transactional
    public void assignTeacherToClassroom(Long classroomId, Long teacherId) {
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
                
        if (classroom.getTeachers().stream().noneMatch(assigned -> assigned.getId().equals(teacherId))) {
            classroom.getTeachers().add(teacher);
            classroomRepository.save(classroom);
        }
    }

    @Transactional
    public PaymentResponse recordPayment(PaymentRequest request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (student.getParent() == null) {
            throw new IllegalArgumentException("Link the student to a parent before recording payment");
        }

        Payment payment = new Payment();
        payment.setStudent(student);
        payment.setParent(student.getParent());
        payment.setAmount(request.amount());
        payment.setMonth(request.month());
        payment.setPaid(true);
        payment.setPaymentDate(LocalDateTime.now());
        return PaymentResponse.from(paymentRepository.save(payment));
    }

    @Transactional
    public void assignStudentToClassroom(Long studentId, Long classroomId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
                
        student.setClassroom(classroom);
        studentRepository.save(student);
    }

    @Transactional
    public void attachStudentToParent(Long studentId, Long parentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Parent parent = parentRepository.findById(parentId)
                .orElseThrow(() -> new ResourceNotFoundException("Parent not found"));
                
        student.setParent(parent);
        studentRepository.save(student);
    }

    public AdminStatsResponse getDashboardStats() {
        return AdminStatsResponse.builder()
                .totalStudents(studentRepository.count())
                .totalTeachers(teacherRepository.count())
                .totalParents(parentRepository.count())
                .totalClassrooms(classroomRepository.count())
                .build();
    }

    @Transactional(readOnly = true)
    public java.util.List<StudentResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(this::mapToStudentResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = true)
    public java.util.List<TeacherResponse> getAllTeachers() {
        return teacherRepository.findAll().stream()
                .map(this::mapToTeacherResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = true)
    public java.util.List<ParentResponse> getAllParents() {
        return parentRepository.findAll().stream()
                .map(this::mapToParentResponse)
                .collect(java.util.stream.Collectors.toList());
    }

    @Transactional(readOnly = true)
    public java.util.List<ClassroomResponse> getAllClassrooms() {
        return classroomRepository.findAll().stream()
                .map(classroom -> {
                    ClassroomResponse res = new ClassroomResponse();
                    res.setId(classroom.getId());
                    res.setName(classroom.getName());
                    res.setGradeLevel(classroom.getLevel());
                    if (classroom.getCapacity() != null) {
                        res.setCapacity(String.valueOf(classroom.getCapacity()));
                    }
                    return res;
                })
                .collect(java.util.stream.Collectors.toList());
    }
    
    // Mappers
    private AdminResponse mapToAdminResponse(User user) {
        AdminResponse res = new AdminResponse();
        res.setId(user.getId());
        res.setEmail(user.getEmail());
        res.setFirstName(user.getFirstName());
        res.setLastName(user.getLastName());
        res.setRole(user.getRole());
        res.setCreatedAt(user.getCreatedAt());
        return res;
    }
    
    public StudentResponse mapToStudentResponse(Student student) {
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
    
    private TeacherResponse mapToTeacherResponse(Teacher teacher) {
        TeacherResponse res = new TeacherResponse();
        res.setId(teacher.getId());
        res.setEmail(teacher.getEmail());
        res.setFirstName(teacher.getFirstName());
        res.setLastName(teacher.getLastName());
        res.setRole(teacher.getRole());
        res.setCreatedAt(teacher.getCreatedAt());
        res.setSubjectSpecialty(teacher.getSubjectSpecialty());
        return res;
    }
    
    private ParentResponse mapToParentResponse(Parent parent) {
        ParentResponse res = new ParentResponse();
        res.setId(parent.getId());
        res.setEmail(parent.getEmail());
        res.setFirstName(parent.getFirstName());
        res.setLastName(parent.getLastName());
        res.setRole(parent.getRole());
        res.setCreatedAt(parent.getCreatedAt());
        res.setPhoneNumber(parent.getPhoneNumber());
        return res;
    }
}
