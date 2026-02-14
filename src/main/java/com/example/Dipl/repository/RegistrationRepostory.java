package com.example.Dipl.repository;

import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepostory extends JpaRepository<Registration, Integer> {
    List<Registration> findByStudentOrderBySlot_StartAtAsc(Users student);
    Optional<Registration> findByIdAndStudent(Integer id, Users student);
    List<Registration> findBySlot_PsychologistOrderBySlot_StartAtAsc(Users psychologist);



}
