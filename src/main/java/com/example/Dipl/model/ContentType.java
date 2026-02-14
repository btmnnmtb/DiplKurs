package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "content_type")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
public class ContentType {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_content_type")
    private Integer id;

    @Column(name = "content_type_name", nullable = false, length = 30)
    private String name; // "Текст" / "Ссылка" / "PDF"
}
