package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(
        name = "psy_reviews",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uq_review_author_psy",
                        columnNames = {"author_user_id", "psy_user_id"}
                )
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PsyReview {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_review")
    private Integer idReview;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "author_user_id",
            nullable = false
    )
    private Users author;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "psy_user_id",
            nullable = false
    )
    private Users psychologist;

    @Column(nullable = false)
    private Integer rating;

    @Column(name = "user_comment", nullable = false, columnDefinition = "text")
    private String userComment;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}
