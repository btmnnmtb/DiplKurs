package com.example.Dipl.repository;

import com.example.Dipl.model.Logs;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface LogsRepository extends JpaRepository<Logs, Integer> {
    @Query("""
           select l from Logs l
           join fetch l.action a
           join fetch l.user u
           order by l.createdAt desc
           """)
    List<Logs> findLatestWithRefs(Pageable pageable);
}

