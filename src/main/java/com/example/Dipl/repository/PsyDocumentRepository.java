package com.example.Dipl.repository;

import com.example.Dipl.model.PsyDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PsyDocumentRepository extends JpaRepository<PsyDocument, Integer> {
    List<PsyDocument> findByPsyUser_IdOrderByUploadedAtDesc(Integer psyUserId);
    Optional<PsyDocument> findByIdAndPsyUser_Id(Integer id, Integer psyUserId);

}