package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "conversations")
@Getter
@Setter
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_conversation")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id", nullable = false)
    private Users createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "last_message_at")
    private LocalDateTime lastMessageAt;

    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "delete_request_status")
    private String deleteRequestStatus;

    @Column(name = "delete_requested_at")
    private LocalDateTime deleteRequestedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delete_requested_by_user_id")
    private Users deleteRequestedBy;

    @Column(name = "delete_reviewed_at")
    private LocalDateTime deleteReviewedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "delete_reviewed_by_user_id")
    private Users deleteReviewedBy;

    @OneToMany(mappedBy = "conversation", fetch = FetchType.LAZY)
    private List<ConversationMember> members = new ArrayList<>();
}
