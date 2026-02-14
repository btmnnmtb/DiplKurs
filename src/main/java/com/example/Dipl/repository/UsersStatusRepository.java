package com.example.Dipl.repository;

import com.example.Dipl.model.UsersStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UsersStatusRepository extends JpaRepository<UsersStatus, Integer> {
    Optional<UsersStatus> findByStatusUsersName (String statusUsersName);


}
