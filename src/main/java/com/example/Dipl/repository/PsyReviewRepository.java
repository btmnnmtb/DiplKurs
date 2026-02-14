package com.example.Dipl.repository;

import com.example.Dipl.model.PsyReview;
import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PsyReviewRepository extends JpaRepository<PsyReview, Integer> {

    Optional<PsyReview> findByAuthorAndPsychologist(Users author, Users psychologist);

    List<PsyReview> findByPsychologistOrderByCreatedAtDesc(Users psychologist);
    void deleteByAuthorAndPsychologist(Users author, Users psychologist);

}
