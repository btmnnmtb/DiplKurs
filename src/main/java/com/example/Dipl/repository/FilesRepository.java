package com.example.Dipl.repository;

import com.example.Dipl.model.UserFile;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FilesRepository extends JpaRepository<UserFile, Integer> {
}
