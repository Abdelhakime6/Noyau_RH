package com.example.templateerp.dao.repositories;

import com.example.templateerp.dao.Entities.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Integer> {

    @Query("SELECT DISTINCT c FROM Conversation c " +
            "LEFT JOIN FETCH c.participants p " +
            "WHERE :userId IN (SELECT pt.id FROM c.participants pt)")
    List<Conversation> findConversationsByUserId(@Param("userId") Integer userId);

    @Query("SELECT c FROM Conversation c " +
            "LEFT JOIN FETCH c.participants " +
            "WHERE c.id = :conversationId")
    Optional<Conversation> findByIdWithParticipants(@Param("conversationId") Integer conversationId);
}