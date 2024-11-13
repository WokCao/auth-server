package com.example.message.repository;

import com.example.message.model.MessageModel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository extends JpaRepository<MessageModel, Long> {
    @Query("SELECT m FROM MessageModel m WHERE (m.senderId = :senderId AND m.recipientId = :recipientId) " +
            "OR (m.senderId = :recipientId AND m.recipientId = :senderId) ORDER BY m.sentAt")
    List<MessageModel> findAllMessagesBetweenUsers(@Param("senderId") String senderId,
                                                   @Param("recipientId") String recipientId);
}
