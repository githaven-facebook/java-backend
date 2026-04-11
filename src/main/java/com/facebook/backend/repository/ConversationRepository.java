package com.facebook.backend.repository;

import com.facebook.backend.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    @Query("SELECT c FROM Conversation c WHERE " +
           "(c.participantOne.id = :userAId AND c.participantTwo.id = :userBId) OR " +
           "(c.participantOne.id = :userBId AND c.participantTwo.id = :userAId)")
    Optional<Conversation> findByParticipants(@Param("userAId") Long userAId, @Param("userBId") Long userBId);

    @Query("SELECT c FROM Conversation c WHERE " +
           "c.participantOne.id = :userId OR c.participantTwo.id = :userId " +
           "ORDER BY c.lastMessageAt DESC NULLS LAST")
    List<Conversation> findUserConversations(@Param("userId") Long userId);
}
