package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "psy_library")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class PsyLibrary {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_psy_library")
    private Integer id;

    // Автор публикации
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "users_id", nullable = false)
    private Users user;

    // Тип: Текст/Ссылка/PDF
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "content_type_id", nullable = false)
    private ContentType contentType;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "library_text", columnDefinition = "text")
    private String libraryText;
    @Column(name = "external_url", columnDefinition = "text")
    private String externalUrl;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "original_filename")
    private String originalFilename;

    // created_at заполняется БД (DEFAULT now())
    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;
    @OneToMany(mappedBy = "library", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("createdAt DESC")
    private java.util.List<LibraryComplaint> complaints = new java.util.ArrayList<>();

}
