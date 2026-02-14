package com.example.Dipl.repository;

import com.example.Dipl.model.ContentType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ContentTypeRepository extends JpaRepository<ContentType, Integer> {
    Optional<ContentType> findByNameIgnoreCase(String name);

}
