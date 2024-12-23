package com.example.message.repository;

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
}
