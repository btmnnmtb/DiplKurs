package com.example.Dipl.model;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
@Entity
@Table(
        name = "psy_documents",
        uniqueConstraints = @UniqueConstraint(name = "uq_psy_documents_file", columnNames = "file_id")
)
@Getter @Setter
public class PsyDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_doc")
    private Integer id;

    // какой психолог загрузил
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "psy_user_id", nullable = false)
    private Users psyUser;

    // файл (files)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "file_id", nullable = false, unique = true)
    private UserFile file;

    // тип документа
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "doc_type_id", nullable = false)
    private DocType docType;

    @Column(name = "uploaded_at", nullable = false)
    private LocalDateTime uploadedAt;

    @PrePersist
    void prePersist() {
        if (uploadedAt == null) uploadedAt = LocalDateTime.now();
    }
}