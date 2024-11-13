package com.example.message.controller;

import com.example.message.dto.Message;
import com.example.message.model.MessageModel;
import com.example.message.assembler.MessageModelAssembler;
import com.example.message.enumeration.MessageStatus;
import com.example.message.enumeration.MessageType;
import com.example.message.error.exception.MessageNotFoundException;
import com.example.message.repository.MessageRepository;
import com.example.message.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
@RestController
public class MessageController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private final MessageRepository messageRepository;
    @Autowired
    private final MessageModelAssembler assembler;

    MessageController(MessageRepository messageRepository, MessageModelAssembler assembler) {
        this.messageRepository = messageRepository;
        this.assembler = assembler;
    }

    @GetMapping("/api/v1/conversations/{receiverId}/messages")
    // CollectionModel<EntityModel<MessageModel>>
    public ResponseEntity<?> allMessages(@PathVariable String receiverId, @RequestHeader("Authorization") String token) {
        if (!isTokenValid(token)) {
            return ResponseEntity.status(401).body("Invalid or expired token");
        }

        token = returnBearer(token);
        String senderId = jwtUtil.extractUsername(token);

        List<EntityModel<MessageModel>> messages = messageRepository.findAllMessagesBetweenUsers(senderId, receiverId).stream()
                .map(message -> EntityModel.of(message, linkTo(methodOn(MessageController.class).allMessages(receiverId, null)).withRel("messages"), linkTo(methodOn(MessageController.class).oneMessage(receiverId, message.getId())).withSelfRel()))
                .collect(Collectors.toList());

        return ResponseEntity.ok(CollectionModel.of(messages, linkTo(methodOn(MessageController.class).allMessages(receiverId, null)).withSelfRel()));
    }

    @GetMapping("/api/v1/conversations/{receiverId}/messages/{id}")
    public EntityModel<MessageModel> oneMessage(@PathVariable String receiverId, @PathVariable Long id) {
        MessageModel message = messageRepository.findById(id)
                .orElseThrow(() -> new MessageNotFoundException(id));

        return EntityModel.of(message,
                linkTo(methodOn(MessageController.class).oneMessage(receiverId, id)).withSelfRel(),
                linkTo(methodOn(MessageController.class).allMessages(receiverId, null)).withRel("messages"));
    }

    @PostMapping("/api/v1/conversations/{receiverId}/messages")
    ResponseEntity<?> newMessage(@RequestBody Message message, @RequestHeader("Authorization") String token) {
        if (!isTokenValid(token)) {
            return ResponseEntity.status(401).body("Invalid or expired token");
        }

        MessageModel newMessage = new MessageModel(
                message.getSenderId(),
                message.getRecipientId(),
                message.getTimestamp(),
                message.getContent(),
                message.isRead(),
                message.getSentAt(),
                MessageStatus.valueOf(message.getStatus()),
                MessageType.valueOf(message.getType()),
                message.getText()
        );

        token = returnBearer(token);
        newMessage.setSenderId(jwtUtil.extractUsername(token));

        EntityModel<MessageModel> entityModel = assembler.toModel(messageRepository.save(newMessage));

        return ResponseEntity
                .created(entityModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(entityModel);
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
