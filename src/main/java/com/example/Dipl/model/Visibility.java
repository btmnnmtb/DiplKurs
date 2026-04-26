package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "visibility")
@Getter
@Setter
public class Visibility {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_visibility")
    private Integer id;

    @Column(name = "name_visibility", nullable = false, unique = true, length = 20)
    private String nameVisibility;
}
