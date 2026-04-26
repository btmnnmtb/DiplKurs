package com.example.Dipl.repository;

import com.example.Dipl.model.Conversation;
import com.example.Dipl.model.ConversationMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Integer> {
    Optional<Conversation> findByIdAndIsActiveTrue(Integer id);

    List<Conversation> findAllByDeleteRequestStatusAndIsActiveTrueOrderByDeleteRequestedAtDesc(String status);

    @Query("""
                select c
                from Conversation c
                join c.members m
                where c.id = :conversationId
                  and m.user.id = :userId
            """)
    Optional<Conversation> findActiveConversationByIdAndMember(Integer conversationId, Integer userId);

    @Query("""
select distinct c
from Conversation c
where c.deleteRequestStatus = 'На рассмотрении'
  and exists (
      select 1
      from ConversationMember cm
      where cm.conversation = c
        and cm.user.id = :psychologistId
  )
order by c.deleteRequestedAt desc
""")
    List<Conversation> findPendingDeleteRequestsForPsychologist(Integer psychologistId);

    @Query("""
            select c
            from Conversation c
            where exists (
                select 1
                from ConversationMember cm
                where cm.conversation = c
                  and cm.user.id = :studentId
            )
            and exists (
                select 1
                from ConversationMember cm
                where cm.conversation = c
                  and cm.user.id = :psychologistId
            )
            and (c.deleteRequestStatus is null or c.deleteRequestStatus <> 'Одобрен')
            """)
    Optional<Conversation> findConversationBetweenStudentAndPsychologist(Integer studentId, Integer psychologistId);
    @Query("""
            select c
            from Conversation c
            where exists (
                select 1
                from ConversationMember cm
                where cm.conversation = c
                  and cm.user.id = :studentId
            )
            and (c.deleteRequestStatus is null or c.deleteRequestStatus <> 'Одобрен')
            order by c.lastMessageAt desc, c.createdAt desc
            """)
    List<Conversation> findAllVisibleForStudent(Integer studentId);

    @Query("""
            select c
            from Conversation c
            where c.id = :conversationId
              and exists (
                  select 1
                  from ConversationMember cm
                  where cm.conversation = c
                    and cm.user.id = :studentId
              )
              and (c.deleteRequestStatus is null or c.deleteRequestStatus <> 'Одобрен')
            """)
    Optional<Conversation> findVisibleForStudentById(Integer conversationId, Integer studentId);
}