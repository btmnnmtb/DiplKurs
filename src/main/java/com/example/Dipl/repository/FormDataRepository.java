package com.example.Dipl.repository;

import com.example.Dipl.model.FormData;
import com.example.Dipl.model.Users;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface FormDataRepository extends JpaRepository<FormData, Integer> {

    Optional<FormData> findTopByUsersOrderByIdDesc(Users users);
    boolean existsByUsers(Users users);
}


