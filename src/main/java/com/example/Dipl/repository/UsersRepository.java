package com.example.Dipl.repository;

import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UsersRepository extends JpaRepository<Users, Integer> {
    boolean existsByEmail (String email);
    Optional<Users> findByEmail(String email);
    @Query("select u from Users u where trim(u.role_id.roleName) = 'Психолог'")
    List<Users> findAllPsychologists();
    @Query("""
        select count(u)
        from Users u
        where trim(u.role_id.roleName) = 'Психолог'
          and trim(u.status_id.statusUsersName) = :status
    """)
    long countPendingPsychologists(String status);

    @Query("""
        select u
        from Users u
        where trim(u.role_id.roleName) = 'Психолог'
          and trim(u.status_id.statusUsersName) = :status
        order by u.id desc
    """)
    List<Users> findTop10PendingPsychologists(String status);

    @Query("""
select u
from Users u
where u.status_id.statusUsersName = :statusUsersName
""")
    List<Users> findAllByStatus_StatusUsersName(String statusUsersName);
    @Query("""
    select u from Users u
    where trim(u.role_id.roleName) = :roleName
    order by u.surname, u.name
""")
    List<Users> findAllByRoleName(@Param("roleName") String roleName);
    boolean existsByEmailIgnoreCase(String email);
    Optional<Users> findByEmailIgnoreCase(String email);
}

