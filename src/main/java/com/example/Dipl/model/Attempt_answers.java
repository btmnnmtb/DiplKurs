package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;


@Entity
@Table(name="attempt_answers",
        uniqueConstraints = @UniqueConstraint(columnNames = {"attempt_id","question_id"}))
@Getter
@Setter
public class Attempt_answers {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_answer")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="attempt_id", nullable=false)
    private Test_attempts attempt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="question_id", nullable=false)
    private Test_questions question;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="selected_option_id")
    private Question_options selectedOption;

    @Column(name="free_text_answer", columnDefinition="text")
    private String freeTextAnswer;

    @Column(name="scale_value")
    private Integer scaleValue;
}