package com.example.message.controller;

import com.example.message.model.ConversationModel;
import com.example.message.repository.ConversationRepository;
import com.example.message.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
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

    @GetMapping("{type}")
    public ResponseEntity<?> getAllConversations(@PathVariable int type, @RequestHeader("Authorization") String token) {
//        if (!isTokenValid(token)) {
//            return ResponseEntity.status(401).body("Invalid or expired token");
//        }

        List<ConversationModel> conversations = conversationRepository.findByType(type);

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
