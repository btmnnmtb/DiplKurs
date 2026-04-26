package com.example.Dipl.model;

import jakarta.persistence.*;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "test_assignments",
        uniqueConstraints = @UniqueConstraint(columnNames = {"test_id","student_user_id"}))
@Getter
@Setter
public class TestAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_assignment")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="test_id", nullable=false)
    private Test test;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="student_user_id", nullable=false)
    private Users student;

    @Column(name="assigned_at", nullable=false)
    private LocalDateTime assignedAt;
}