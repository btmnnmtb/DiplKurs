package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "users_status")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class UsersStatus {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_status_users")
    private Integer id;

    @Column(name = "status_users_name", nullable = false, length = 20)
    private String statusUsersName;
}
