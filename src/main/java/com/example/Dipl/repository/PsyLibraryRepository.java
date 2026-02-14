package com.example.Dipl.repository;

import com.example.Dipl.model.PsyLibrary;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface PsyLibraryRepository extends JpaRepository<PsyLibrary, Integer> {

    List<PsyLibrary> findAllByOrderByCreatedAtDesc();

    List<PsyLibrary> findAllByUser_IdOrderByCreatedAtDesc(Integer userId);

    Optional<PsyLibrary> findByIdAndUser_Id(Integer id, Integer userId);

    boolean existsByIdAndUser_Id(Integer id, Integer userId);

    @Query("""
        select distinct p
        from PsyLibrary p
        left join fetch p.complaints c
        left join fetch c.author a
        order by p.createdAt desc
    """)
    List<PsyLibrary> findAllWithComplaints();

    @Query("""
        select distinct p
        from PsyLibrary p
        left join fetch p.user u
        left join fetch p.contentType ct
        left join fetch p.complaints c
        left join fetch c.author a
        order by p.createdAt desc
    """)
    List<PsyLibrary> findAllForAdmin();
}
