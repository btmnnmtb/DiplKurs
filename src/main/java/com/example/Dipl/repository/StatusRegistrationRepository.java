package com.example.Dipl.repository;

import com.example.Dipl.model.ScheduleSlots;
import com.example.Dipl.model.StatusRegistration;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;

public interface StatusRegistrationRepository extends JpaRepository<StatusRegistration, Integer> {
    Optional<StatusRegistration> findByName(String name);

}
