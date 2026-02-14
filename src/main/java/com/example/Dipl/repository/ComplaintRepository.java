package com.example.Dipl.repository;

import com.example.Dipl.model.Complaint;
import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ComplaintRepository extends JpaRepository<Complaint, Integer> {

    List<Complaint> findAllByTarget_IdOrderByCreatedAtDesc(Integer targetId);

    long countByTarget_Id(Integer targetId);

    @Query("""
   select distinct c.target
   from Complaint c
""")
    List<Users> findTargetsWithComplaints();

    @Query("""
       select c
       from Complaint c
       join fetch c.author
       join fetch c.target
       where c.target.id in :ids
       order by c.target.id desc, c.createdAt desc
    """)
    List<Complaint> findAllByTargetIds(@Param("ids") List<Integer> ids);
}
