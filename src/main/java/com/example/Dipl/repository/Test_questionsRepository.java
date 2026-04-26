package com.example.Dipl.repository;

import com.example.Dipl.model.Test_questions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface Test_questionsRepository extends JpaRepository<Test_questions, Integer> {
    boolean existsByTest_IdAndPosition(Integer testId, Integer position);

}
