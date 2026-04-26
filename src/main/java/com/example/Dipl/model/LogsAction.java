package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.Id;


@Entity
@Getter
@Setter
@Table(name = "logs_action")
public class LogsAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_logs_action")
    private Integer id;

    @Column(name = "name_action", nullable = false, unique = true, length = 30)
    private String name;

}
