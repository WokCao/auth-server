package com.example.message.controller;

import com.example.message.model.ConversationModel;
import com.example.message.model.MessageModel;
import com.example.message.repository.ConversationRepository;
import com.example.message.repository.MessageRepository;
import com.example.message.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.EntityModel;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private ConversationRepository conversationRepository;
    @Autowired
    private MessageRepository messageRepository;

    @GetMapping("{type}")
    public ResponseEntity<?> getAllConversations(@PathVariable int type, @RequestHeader("Authorization") String token) {
//        if (!isTokenValid(token)) {
//            return ResponseEntity.status(401).body("Invalid or expired token");
//        }

        List<ConversationModel> conversations = conversationRepository.findByType(type);

        Pageable pageable = PageRequest.of(0, 1);
        for (ConversationModel conversation : conversations) {
            List<MessageModel> latestMessages = conversationRepository.findLatestMessagesByConversationId(conversation.getId(), pageable);
            conversation.setListMessages(latestMessages);
        }

        return ResponseEntity.ok(conversations);
    }

    private boolean isTokenValid(String token) {
        token = returnBearer(token);
        return jwtUtil.validateToken(token);
    }

    private String returnBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }

}
