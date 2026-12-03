package ma.ecole.api.service;

import ma.ecole.api.dto.*;
import ma.ecole.api.entity.*;
import ma.ecole.api.exception.ResourceNotFoundException;
import ma.ecole.api.repository.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static ma.ecole.api.entity.ParentNotification.Kind.ASSIGNMENT_POSTED;
import static ma.ecole.api.entity.ParentNotification.Kind.GRADE_POSTED;

@Service
public class TeacherService {
    private final CourseRepository courseRepository;
    private final AssignmentRepository assignmentRepository;
    private final AnnouncementRepository announcementRepository;
    private final GradeRepository gradeRepository;
    private final ClassroomRepository classroomRepository;
    private final TeacherRepository teacherRepository;
    private final StudentRepository studentRepository;
    private final NotificationService notificationService;

    public TeacherService(CourseRepository courseRepository, AssignmentRepository assignmentRepository, AnnouncementRepository announcementRepository, GradeRepository gradeRepository, ClassroomRepository classroomRepository, TeacherRepository teacherRepository, StudentRepository studentRepository, NotificationService notificationService) {
        this.courseRepository = courseRepository;
        this.assignmentRepository = assignmentRepository;
        this.announcementRepository = announcementRepository;
        this.gradeRepository = gradeRepository;
        this.classroomRepository = classroomRepository;
        this.teacherRepository = teacherRepository;
        this.studentRepository = studentRepository;
        this.notificationService = notificationService;
    }

    private void verifyTeacherAssignedToClassroom(Teacher teacher, Classroom classroom) {
        if (classroom.getTeachers().stream().noneMatch(assigned -> assigned.getId().equals(teacher.getId()))) {
            throw new AccessDeniedException("Teacher is not assigned to this classroom");
        }
    }

    private void verifyTeacherCanGradeStudent(Teacher teacher, Student student) {
        if (student.getClassroom() == null) {
            throw new AccessDeniedException("Student is not in any of your assigned classrooms");
        }
        verifyTeacherAssignedToClassroom(teacher, student.getClassroom());
    }

    @Transactional(readOnly = true)
    public List<ClassroomResponse> getClassrooms(Long teacherId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        return teacher.getClassrooms().stream().map(classroom -> {
            ClassroomResponse response = new ClassroomResponse();
            response.setId(classroom.getId());
            response.setName(classroom.getName());
            response.setGradeLevel(classroom.getLevel());
            return response;
        }).toList();
    }

    @Transactional(readOnly = true)
    public List<StudentSummary> getClassroomStudents(Long teacherId, Long classroomId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
        verifyTeacherAssignedToClassroom(teacher, classroom);
        return studentRepository.findByClassroomIdOrderByLastNameAscFirstNameAsc(classroomId).stream()
                .map(student -> new StudentSummary(student.getId(), student.getFirstName(),
                        student.getLastName(), student.getStudentNumber()))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getClassroomCourses(Long teacherId, Long classroomId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
        verifyTeacherAssignedToClassroom(teacher, classroom);
        return courseRepository.findByClassroomId(classroomId).stream()
                .map(this::mapToCourseResponse)
                .toList();
    }

    @Transactional
    public CourseResponse createCourse(Long teacherId, CreateCourseRequest request) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        Classroom classroom = classroomRepository.findById(request.getClassroomId())
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        verifyTeacherAssignedToClassroom(teacher, classroom);

        Course course = new Course();
        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setFileUrl(request.getFileUrl());
        course.setTeacher(teacher);
        course.setClassroom(classroom);

        course = courseRepository.save(course);
        return mapToCourseResponse(course);
    }

    @Transactional
    public AssignmentResponse createAssignment(Long teacherId, CreateAssignmentRequest request, Long classroomId) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        Classroom classroom = classroomRepository.findById(classroomId)
                .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));

        verifyTeacherAssignedToClassroom(teacher, classroom);

        Assignment assignment = new Assignment();
        assignment.setTitle(request.getTitle());
        assignment.setDescription(request.getDescription());
        assignment.setDueDate(request.getDueDate());
        assignment.setTeacher(teacher);
        assignment.setClassroom(classroom);
        assignment = assignmentRepository.save(assignment);
        for (Student student : classroom.getStudents()) {
            notificationService.queueForParent(student, ASSIGNMENT_POSTED, assignment.getTitle());
        }
        return mapToAssignmentResponse(assignment);
    }

    @Transactional
    public AnnouncementResponse createAnnouncement(Long authorId, CreateAnnouncementRequest request, Long classroomId) {
        Teacher teacher = teacherRepository.findById(authorId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        
        Announcement announcement = new Announcement();
        announcement.setTitle(request.getTitle());
        announcement.setContent(request.getContent());
        
        if (classroomId != null) {
            Classroom classroom = classroomRepository.findById(classroomId)
                    .orElseThrow(() -> new ResourceNotFoundException("Classroom not found"));
            verifyTeacherAssignedToClassroom(teacher, classroom);
            announcement.setClassroom(classroom);
        }
        
        announcement.setAuthor(teacher);
        announcement = announcementRepository.save(announcement);
        return mapToAnnouncementResponse(announcement);
    }

    @Transactional
    public GradeResponse assignGrade(Long teacherId, Long studentId, CreateGradeRequest request) {
        Teacher teacher = teacherRepository.findById(teacherId)
                .orElseThrow(() -> new ResourceNotFoundException("Teacher not found"));
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        verifyTeacherCanGradeStudent(teacher, student);

        Grade grade = new Grade();
        grade.setScore(request.getScore());
        grade.setSubject(request.getSubject());
        grade.setRemarks(request.getRemarks());
        grade.setTeacher(teacher);
        grade.setStudent(student);
        grade = gradeRepository.save(grade);
        notificationService.queueForParent(student, GRADE_POSTED, grade.getSubject());
        return mapToGradeResponse(grade);
    }

    // Mappers
    public CourseResponse mapToCourseResponse(Course course) {
        CourseResponse res = new CourseResponse();
        res.setId(course.getId());
        res.setTitle(course.getTitle());
        res.setDescription(course.getDescription());
        res.setFileUrl(course.getFileUrl());
        res.setTeacherId(course.getTeacher().getId());
        res.setTeacherName(course.getTeacher().getFirstName() + " " + course.getTeacher().getLastName());
        res.setClassroomId(course.getClassroom().getId());
        res.setCreatedAt(course.getCreatedAt());
        return res;
    }

    public AssignmentResponse mapToAssignmentResponse(Assignment assignment) {
        AssignmentResponse res = new AssignmentResponse();
        res.setId(assignment.getId());
        res.setTitle(assignment.getTitle());
        res.setDescription(assignment.getDescription());
        res.setDueDate(assignment.getDueDate());
        res.setTeacherId(assignment.getTeacher().getId());
        res.setTeacherName(assignment.getTeacher().getFirstName() + " " + assignment.getTeacher().getLastName());
        res.setClassroomId(assignment.getClassroom().getId());
        res.setCreatedAt(assignment.getCreatedAt());
        return res;
    }

    public AnnouncementResponse mapToAnnouncementResponse(Announcement announcement) {
        AnnouncementResponse res = new AnnouncementResponse();
        res.setId(announcement.getId());
        res.setTitle(announcement.getTitle());
        res.setContent(announcement.getContent());
        res.setAuthorId(announcement.getAuthor().getId());
        res.setAuthorName(announcement.getAuthor().getFirstName() + " " + announcement.getAuthor().getLastName());
        if (announcement.getClassroom() != null) {
            res.setClassroomId(announcement.getClassroom().getId());
        }
        res.setCreatedAt(announcement.getCreatedAt());
        return res;
    }

    public GradeResponse mapToGradeResponse(Grade grade) {
        GradeResponse res = new GradeResponse();
        res.setId(grade.getId());
        res.setScore(grade.getScore());
        res.setSubject(grade.getSubject());
        res.setRemarks(grade.getRemarks());
        res.setStudentId(grade.getStudent().getId());
        res.setStudentName(grade.getStudent().getFirstName() + " " + grade.getStudent().getLastName());
        res.setTeacherId(grade.getTeacher().getId());
        res.setTeacherName(grade.getTeacher().getFirstName() + " " + grade.getTeacher().getLastName());
        res.setCreatedAt(grade.getCreatedAt());
        return res;
    }
}
