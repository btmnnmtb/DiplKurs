package com.example.Dipl.repository;

import com.example.Dipl.model.ConversationMember;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface ConversationMemberRepository extends JpaRepository<ConversationMember, Integer> {
    boolean existsByConversation_IdAndUser_Id(Integer conversationId, Integer userId);
    @Query("""
select c.id
from Conversation c
where exists (
    select 1
    from ConversationMember cm
    where cm.conversation = c
      and cm.user.id = :firstUserId
)
and exists (
    select 1
    from ConversationMember cm
    where cm.conversation = c
      and cm.user.id = :secondUserId
)
and (c.deleteRequestStatus is null or c.deleteRequestStatus <> 'Одобрен')
order by c.createdAt desc
limit 1
""")
    Optional<Integer> findExistingNotDeletedDialogId(Integer firstUserId, Integer secondUserId);
    List<ConversationMember> findByConversationId(Integer conversationId);
}


