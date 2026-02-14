package com.example.Dipl.repository;

import com.example.Dipl.model.LibraryComplaint;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface LibraryComplaintRepository extends JpaRepository<LibraryComplaint, Integer> {
    boolean existsByLibraryIdAndAuthorId(Integer libraryId, Integer authorId);
    long countByResolvedAtIsNull();

    List<LibraryComplaint> findTop10ByOrderByCreatedAtDesc();

}