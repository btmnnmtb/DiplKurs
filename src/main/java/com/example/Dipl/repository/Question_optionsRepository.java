package com.example.Dipl.repository;

import com.example.Dipl.model.Question_options;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.CrudRepository;

public interface Question_optionsRepository extends JpaRepository<Question_options, Integer> {
    boolean existsByQuestion_IdAndPosition(Integer questionId, Integer position);


}
