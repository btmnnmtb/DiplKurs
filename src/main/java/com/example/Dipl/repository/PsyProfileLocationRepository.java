package com.example.Dipl.repository;

import com.example.Dipl.model.PsyProfileLocation;
import com.example.Dipl.model.PsyProfileLocationId;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PsyProfileLocationRepository
        extends JpaRepository<PsyProfileLocation, PsyProfileLocationId> {

    boolean existsByIdPsyUserIdAndIdLocationId(
            Integer psyUserId,
            Integer locationId
    );

    List<PsyProfileLocation> findAllByIdPsyUserId(Integer psyUserId);
}
