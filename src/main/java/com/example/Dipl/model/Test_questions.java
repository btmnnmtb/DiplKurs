package com.example.Dipl.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import jakarta.persistence.Id;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@Table(name="test_questions",
        uniqueConstraints = @UniqueConstraint(columnNames = {"test_id","positions"}))
public class Test_questions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name="id_question")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="test_id", nullable=false)
    private Test test;

    @Column(name="question_text", nullable=false, columnDefinition="text")
    private String text;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="question_type_id", nullable=false)
    private QuestionType type;

    @Column(name = "positions",nullable=false)
    private Integer position;

    @OneToMany(mappedBy="question", cascade=CascadeType.ALL, orphanRemoval=true)
    @OrderBy("position asc")
    private List<Question_options> options = new ArrayList<>();
}