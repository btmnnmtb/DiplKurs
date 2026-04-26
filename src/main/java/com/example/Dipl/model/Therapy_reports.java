package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@Table(name = "therapy_reports")
public class Therapy_reports {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_report")
    private Integer idReport;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "registration_id", nullable = false)
    private Registration registration;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Users student;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "psychologist_id", nullable = false)
    private Users psychologist;

    @Column(name = "emotional_state_before")
    private Integer emotionalStateBefore;

    @Column(name = "emotional_state_after")
    private Integer emotionalStateAfter;

    @Column(name = "session_notes", nullable = false)
    private String sessionNotes;

    @Column(name = "recommendations")
    private String recommendations;

    @Column(name = "follow_up_needed")
    private Boolean followUpNeeded;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
}