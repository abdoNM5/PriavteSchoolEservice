package ma.ecole.api.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

@Entity
@Table(name = "parents")
@Data
@EqualsAndHashCode(callSuper = true, exclude = {"children", "payments"})
@ToString(exclude = {"children", "payments"})
@NoArgsConstructor
public class Parent extends User {
    
    @Column(nullable = false, length = 20)
    private String phoneNumber;
    
    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY)
    private java.util.List<Student> children = new java.util.ArrayList<>();

    @OneToMany(mappedBy = "parent", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private java.util.List<Payment> payments = new java.util.ArrayList<>();
}
