package com.example.Dipl.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "form_data")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class FormData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_form_data")
    private Integer id;

    // users_id -> users(id_users)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "users_id", nullable = false)
    private Users users;

    @Column(name = "users_problems", nullable = false, columnDefinition = "text")

    private String problems;

    @Column(name = "problem_duration", nullable = false, length = 30)
    private String problemDuration;

    @Column(name = "impact_study")
    private Integer impactStudy;

    @Column(name = "impact_sleep")
    private Integer impactSleep;
}
