package com.example.message.repository;

import com.example.message.dto.UnReadMessagesDto;
import com.example.message.model.MessageModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<MessageModel, Long> {
    @Modifying
    @Transactional
    @Query("UPDATE MessageModel m SET m.readAt = :readAt WHERE m.conversation.id = :conversationId AND m.id = :messageId")
    void markMessageRead(@Param("conversationId") Long conversationId,
                         @Param("messageId") Long messageId,
                         @Param("readAt") Long readAt);
    //Native query is required when use database-specific functions such as array_agg (this is JPQL)
    @Query(value = "SELECT m.conversation_id AS \"conversationId\", array_agg(m.id) AS \"unReadMessageIds\" FROM messages m WHERE m.read_at = 0 AND m.sender_id != :userId GROUP BY m.conversation_id", nativeQuery = true)
    List<Object[]> findUnReadMessagesByUserId(@Param("userId") Long userId);
}
