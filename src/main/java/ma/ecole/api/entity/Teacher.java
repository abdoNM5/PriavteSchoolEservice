package ma.ecole.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Entity
@Table(name = "teachers")
@Data
@EqualsAndHashCode(callSuper = true, exclude = {"classrooms", "courses", "assignments"})
@ToString(exclude = {"classrooms", "courses", "assignments"})
@NoArgsConstructor
public class Teacher extends User {
    
    @Column(nullable = false, length = 100)
    private String subjectSpecialty;

    @ManyToMany(mappedBy = "teachers", fetch = FetchType.LAZY)
    private java.util.List<Classroom> classrooms = new java.util.ArrayList<>();

    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
    private java.util.List<Course> courses = new java.util.ArrayList<>();

    @OneToMany(mappedBy = "teacher", fetch = FetchType.LAZY)
    private java.util.List<Assignment> assignments = new java.util.ArrayList<>();
}
