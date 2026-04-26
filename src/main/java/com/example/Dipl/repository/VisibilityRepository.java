package com.example.Dipl.repository;

import com.example.Dipl.model.Visibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VisibilityRepository extends JpaRepository<Visibility, Integer> {
    Optional<Visibility> findByNameVisibility(String nameVisibility);
}
