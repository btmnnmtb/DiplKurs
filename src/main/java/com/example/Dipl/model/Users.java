package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.OffsetDateTime;

@Entity
@Table(
        name = "users",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_users_email", columnNames = "email")
        }
)
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class Users {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_users")
    private Integer id;

    @Column(name = "users_name", nullable = false, length = 30)
    private String name;

    @Column(name = "users_surname", nullable = false, length = 30)
    private String surname;

    @Column(name = "users_midlename", length = 40)
    private String midlename;

    @Column(name = "users_age", nullable = false)
    private Integer age;

    @Column(name = "users_phone", nullable = false, length = 20)
    private String phone;

    @Column(name = "email", nullable = false, length = 50)
    private String email;

    @Column(name = "hash_password", nullable = false, length = 255)
    private String passwordHash;

    // FK role_id -> roles(id_role)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "role_id", nullable = false)
    private Roles role_id;

    // FK user_status_id -> users_status(id_status_users)
    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "user_status_id", nullable = false)
    private UsersStatus status_id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "avatar_file_id")
    private UserFile avatarFile;
    @Column(name = "reset_code", length = 10)
    private String resetCode;

    @Column(name = "reset_code_expires_at")
    private OffsetDateTime resetCodeExpiresAt;


}
