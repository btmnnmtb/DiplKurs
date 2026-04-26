package com.example.Dipl.repository;

import com.example.Dipl.model.Registration;
import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface RegistrationRepostory extends JpaRepository<Registration, Integer> {
    List<Registration> findByStudentOrderBySlot_StartAtAsc(Users student);
    Optional<Registration> findByIdAndStudent(Integer id, Users student);
    List<Registration> findBySlot_PsychologistOrderBySlot_StartAtAsc(Users psychologist);
    Optional<Registration> findBySlot_Id(Integer slotId);
    Optional<Registration> findFirstByStudentAndSlot_PsychologistOrderBySlot_StartAtDesc(Users student, Users psychologist);
    @Query("""
       select r
       from Registration r
       join fetch r.student st
       join fetch r.slot sl
       join fetch sl.psychologist ps
       join fetch r.location loc
       join fetch r.status stat
       where r.id = :id
       """)
    Optional<Registration> findByIdForVideo(@Param("id") Integer id);



}
