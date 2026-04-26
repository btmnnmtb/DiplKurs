package com.example.Dipl.repository;

import com.example.Dipl.model.TestAssignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TestAssignmentRepository extends JpaRepository<TestAssignment, Integer> {
    boolean existsByTest_IdAndStudent_Id(Integer testId, Integer studentId);
    void deleteByTest_Id(Integer testId);
    List<TestAssignment> findAllByTest_Id(Integer testId);
}