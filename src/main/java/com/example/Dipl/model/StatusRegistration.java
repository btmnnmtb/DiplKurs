package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "status_registration")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class StatusRegistration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_status")
    private Integer id;

    @Column(name = "status_name", length = 20)
    private String name;
}
