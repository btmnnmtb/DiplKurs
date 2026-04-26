package com.example.Dipl.repository;

import com.example.Dipl.model.QuestionType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface Question_typeRepository extends JpaRepository<QuestionType, Integer> {
    Optional<QuestionType> findByName(String questionTypeName);
}
