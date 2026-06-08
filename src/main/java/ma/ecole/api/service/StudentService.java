package ma.ecole.api.service;

import ma.ecole.api.dto.*;
import ma.ecole.api.entity.*;
import ma.ecole.api.exception.ResourceNotFoundException;
import ma.ecole.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StudentService {
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final AnnouncementRepository announcementRepository;
    private final AssignmentRepository assignmentRepository;
    private final GradeRepository gradeRepository;

    public StudentService(StudentRepository studentRepository, CourseRepository courseRepository, AnnouncementRepository announcementRepository, AssignmentRepository assignmentRepository, GradeRepository gradeRepository) {
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
        this.announcementRepository = announcementRepository;
        this.assignmentRepository = assignmentRepository;
        this.gradeRepository = gradeRepository;
    }

    @Transactional(readOnly = true)
    public List<CourseResponse> getCourses(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (student.getClassroom() == null) return Collections.emptyList();
        
        return courseRepository.findByClassroomId(student.getClassroom().getId())
                .stream()
                .map(this::mapToCourseResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AnnouncementResponse> getAnnouncements(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        Long classroomId = student.getClassroom() != null ? student.getClassroom().getId() : null;
        
        return announcementRepository.findByClassroomIdOrClassroomIsNull(classroomId)
                .stream()
                .map(this::mapToAnnouncementResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<AssignmentResponse> getAssignments(Long studentId) {
        Student student = studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        if (student.getClassroom() == null) return Collections.emptyList();

        return assignmentRepository.findByClassroomId(student.getClassroom().getId())
                .stream()
                .map(this::mapToAssignmentResponse)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<GradeResponse> getGrades(Long studentId) {
        return gradeRepository.findByStudentId(studentId)
                .stream()
                .map(this::mapToGradeResponse)
                .collect(Collectors.toList());
    }

    // Mappers
    private CourseResponse mapToCourseResponse(Course course) {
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

    private AnnouncementResponse mapToAnnouncementResponse(Announcement announcement) {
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

    private AssignmentResponse mapToAssignmentResponse(Assignment assignment) {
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

    private GradeResponse mapToGradeResponse(Grade grade) {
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
