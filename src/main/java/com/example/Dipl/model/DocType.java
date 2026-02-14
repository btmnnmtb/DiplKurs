package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "doc_type")
@Getter @Setter
public class DocType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_doc_type")
    private Integer id;

    @Column(name = "doc_type_name", nullable = false, unique = true, length = 30)
    private String docTypeName;
}
