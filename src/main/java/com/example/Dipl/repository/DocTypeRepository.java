package com.example.Dipl.repository;

import com.example.Dipl.model.DocType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocTypeRepository extends JpaRepository<DocType, Integer> {
    List<DocType> findAllByOrderByDocTypeNameAsc();
}
