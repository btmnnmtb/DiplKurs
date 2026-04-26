package com.example.Dipl.repository;

import com.example.Dipl.model.LogsAction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface LogsActionRepository extends JpaRepository<LogsAction, Integer> {
    Optional<LogsAction> findByName(String name);
}