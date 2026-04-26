package com.example.Dipl.repository;

import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Therapy_reports;
import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;


public interface ReportRepository extends JpaRepository<Therapy_reports, Integer> {
    Optional<Therapy_reports> findByRegistration(Registration registration);
    List<Therapy_reports> findAllByPsychologistOrderByCreatedAtDesc(Users psychologist);


}
