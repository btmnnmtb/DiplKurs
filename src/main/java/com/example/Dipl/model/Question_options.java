package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Getter
@Setter
@Table(name="question_options",
        uniqueConstraints = @UniqueConstraint(columnNames = {"question_id","positions"}))
public class Question_options {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_option")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="question_id", nullable=false)
    private Test_questions question;

    @Column(name="option_text", nullable=false, columnDefinition="text")
    private String text;

    @Column(name="option_value")
    private BigDecimal value;

    @Column(name="positions", nullable=false)
    private Integer position;
}