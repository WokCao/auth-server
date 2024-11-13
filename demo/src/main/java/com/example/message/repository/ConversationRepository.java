package com.example.message.repository;

import com.example.message.model.ConversationModel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ConversationRepository extends JpaRepository<ConversationModel, Long> {
    List<ConversationModel> findByType(int type);
}
