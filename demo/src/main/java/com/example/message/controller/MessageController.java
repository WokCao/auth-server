package com.example.message.controller;

import com.example.message.dto.Message;
import com.example.message.model.ConversationModel;
import com.example.message.model.MessageModel;
import com.example.message.assembler.MessageModelAssembler;
import com.example.message.enumeration.MessageStatus;
import com.example.message.enumeration.MessageType;
import com.example.message.error.exception.MessageNotFoundException;
import com.example.message.repository.ConversationRepository;
import com.example.message.repository.MessageRepository;
import com.example.message.util.JwtUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private ConversationRepository conversationRepository;
    @Autowired
    private final MessageRepository messageRepository;
    @Autowired
    private final MessageModelAssembler assembler;

    MessageController(MessageRepository messageRepository, MessageModelAssembler assembler) {
        this.messageRepository = messageRepository;
        this.assembler = assembler;
    }

    @GetMapping("{conversationId}")
    // CollectionModel<EntityModel<MessageModel>>
    public ResponseEntity<?> allMessages(@PathVariable long conversationId, @RequestHeader("Authorization") String token) {
//        if (!isTokenValid(token)) {
//            return ResponseEntity.status(401).body("Invalid or expired token");
//        }

        Optional<ConversationModel> conversation = conversationRepository.findById(conversationId);

//        List<EntityModel<MessageModel>> messages = messageRepository.findAllMessagesBetweenUsers(senderId, receiverId).stream()
//                .map(message -> EntityModel.of(message, linkTo(methodOn(MessageController.class).allMessages(receiverId, null)).withRel("messages"), linkTo(methodOn(MessageController.class).oneMessage(receiverId, message.getId())).withSelfRel()))
//                .collect(Collectors.toList());
//
//        return ResponseEntity.ok(CollectionModel.of(messages, linkTo(methodOn(MessageController.class).allMessages(receiverId, null)).withSelfRel()));
        return ResponseEntity.ok(conversation.get());
    }

    @GetMapping("{conversationId}/{id}")
    public EntityModel<MessageModel> oneMessage(@PathVariable long conversationId, @PathVariable Long id) {
        MessageModel message = messageRepository.findById(id)
                .orElseThrow(() -> new MessageNotFoundException(id));

        return EntityModel.of(message,
                linkTo(methodOn(MessageController.class).oneMessage(conversationId, id)).withSelfRel(),
                linkTo(methodOn(MessageController.class).allMessages(conversationId, null)).withRel("messages"));
    }

    @PostMapping("{conversationId}")
    ResponseEntity<?> newMessage(@RequestBody Message message, @PathVariable long conversationId, @RequestHeader("Authorization") String token) {
        if (!isTokenValid(token)) {
            return ResponseEntity.status(401).body("Invalid or expired token");
        }

        MessageModel newMessage = new MessageModel(
                message.getSenderId(),
                message.getTimestamp(),
                message.getContent(),
                message.isRead(),
                message.getSentAt(),
                MessageStatus.valueOf(message.getStatus()),
                MessageType.valueOf(message.getType()),
                message.getText()
        );

        Optional<ConversationModel> conversationModel = conversationRepository.findById(conversationId);
        if (conversationModel.isEmpty()) {
            return ResponseEntity.status(404).body("Conversation not found");
        }

        ConversationModel conversation = conversationModel.get();
        newMessage.setConversation(conversation);
        conversation.addMessage(newMessage);
        conversationRepository.save(conversation);

        token = returnBearer(token);
        newMessage.setSenderId(jwtUtil.extractUsername(token));

        EntityModel<MessageModel> messageModel = EntityModel.of(newMessage,
                WebMvcLinkBuilder.linkTo(methodOn(MessageController.class).oneMessage(conversationId, newMessage.getId())).withSelfRel(),
                linkTo(methodOn(MessageController.class).allMessages(conversationId, null)).withRel("messages"));


//        EntityModel<MessageModel> entityModel = assembler.toModel(messageRepository.save(newMessage));

        return ResponseEntity
                .created(messageModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(messageModel);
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
