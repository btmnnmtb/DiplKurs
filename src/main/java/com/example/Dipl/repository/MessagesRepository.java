package com.example.Dipl.repository;

import com.example.Dipl.model.Messages;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessagesRepository extends JpaRepository<Messages, Integer> {
    List<Messages> findByConversation_IdAndDeletedAtIsNullOrderByCreatedAtAsc(Integer conversationId);

}
