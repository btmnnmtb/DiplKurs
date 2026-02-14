package com.example.Dipl.repository;

import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import com.example.Dipl.model.Education;

import java.util.Optional;

public interface EducationRepository extends JpaRepository<Education, Integer> {
    Optional<Education> findByName(String name);
}
