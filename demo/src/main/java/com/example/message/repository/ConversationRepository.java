package com.example.message.repository;

import com.example.message.model.ConversationModel;
import com.example.message.model.MessageModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface ConversationRepository extends JpaRepository<ConversationModel, Long> {
    List<ConversationModel> findByType(String type);

    @Query("SELECT m FROM MessageModel m WHERE m.conversation.id = :conversationId ORDER BY m.timestamp DESC")
    List<MessageModel> findLatestMessagesByConversationId(Long conversationId, org.springframework.data.domain.Pageable pageable);

}
