package com.example.message.controller;

import com.example.message.dto.MessageDto;
import com.example.message.dto.UnReadMessagesDto;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.hateoas.CollectionModel;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.IanaLinkRelations;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;
@RestController
@RequestMapping("/api/v1/messages")
public class MessageController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private final ConversationRepository conversationRepository;
    @Autowired
    private final MessageRepository messageRepository;
    @Autowired
    private final MessageModelAssembler assembler;

    MessageController(ConversationRepository conversationRepository, MessageRepository messageRepository, MessageModelAssembler assembler) {
        this.conversationRepository = conversationRepository;
        this.messageRepository = messageRepository;
        this.assembler = assembler;
    }

    @GetMapping("{conversationId}") // get all messages in a conversation
    public ResponseEntity<?> allMessages(@PathVariable("conversationId") long conversationId, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        Optional<ConversationModel> conversationOptional = conversationRepository.findById(conversationId);
        if (conversationOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        List<EntityModel<MessageModel>> messages = conversationOptional.get().getListMessages().stream()
                .sorted(Comparator.comparingLong(MessageModel::getSentAt))
                .map(message -> EntityModel.of(message, linkTo(methodOn(MessageController.class).oneMessage(conversationId, message.getId(), token)).withSelfRel()))
                .toList();

        return ResponseEntity.ok(CollectionModel.of(messages, linkTo(methodOn(MessageController.class).allMessages(conversationId, null)).withSelfRel()));
    }

    @GetMapping("{conversationId}/pinned") // get all messages with pin in a conversation
    public ResponseEntity<?> allMessagesWithPin(@PathVariable("conversationId") long conversationId, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        Optional<ConversationModel> conversationOptional = conversationRepository.findById(conversationId);
        if (conversationOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        List<EntityModel<MessageModel>> messages = conversationOptional.get().getListMessages().stream()
                .filter(MessageModel::isPinned)
                .map(message -> EntityModel.of(message, linkTo(methodOn(MessageController.class).oneMessage(conversationId, message.getId(), token)).withSelfRel()))
                .toList();

        return ResponseEntity.ok(CollectionModel.of(messages, linkTo(methodOn(MessageController.class).allMessages(conversationId, null)).withSelfRel()));
    }

    @DeleteMapping("{conversationId}")
    public ResponseEntity<?> deleteAllMessages(@PathVariable("conversationId") long conversationId, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        Optional<ConversationModel> conversationOptional = conversationRepository.findById(conversationId);
        if (conversationOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT).build();
        }

        List<Long> idsToDelete = new ArrayList<>();

        conversationOptional.get().getListMessages()
                .forEach(message -> idsToDelete.add(message.getId()));

        for (Long idToDelete : idsToDelete) {
            messageRepository.deleteById(idToDelete);
        }

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("{conversationId}/messageId/{id}") // get a message in a conversation
    public ResponseEntity<?> oneMessage(@PathVariable("conversationId") long conversationId, @PathVariable("id") Long id, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        MessageModel message = messageRepository.findById(id)
                .orElseThrow(() -> new MessageNotFoundException(id));

        return ResponseEntity.ok(
                EntityModel.of(message,
                linkTo(methodOn(MessageController.class).oneMessage(conversationId, id, token)).withSelfRel(),
                linkTo(methodOn(MessageController.class).allMessages(conversationId, token)).withRel("messages")));
    }

    @PatchMapping("{conversationId}/messageId/{id}/updateMessage") // update a message in a conversation
    public ResponseEntity<?> updateAMessage(@PathVariable("conversationId") long conversationId, @PathVariable("id") Long id, @RequestBody Map<String, String> body, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        MessageModel message = messageRepository.findById(id).orElseThrow(() -> new MessageNotFoundException(id));

        if (body.get("content") == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        message.setContent(body.get("content"));
        message.setTimestamp(System.currentTimeMillis());

        try {
            // don't  need to update in conversation repository
            messageRepository.save(message);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
        }
    }

    @PatchMapping("{conversationId}/messageId/{id}/pinMessage") // pin a message in a conversation
    public ResponseEntity<?> pinAMessage(@PathVariable("conversationId") long conversationId, @PathVariable("id") Long id, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        MessageModel message = messageRepository.findById(id).orElseThrow(() -> new MessageNotFoundException(id));

        message.setPinned(true);

        try {
            // don't  need to update in conversation repository
            messageRepository.save(message);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
        }
    }

    @PatchMapping("{conversationId}/messageId/{id}/unPinMessage") // update a message in a conversation
    public ResponseEntity<?> unPinAMessage(@PathVariable("conversationId") long conversationId, @PathVariable("id") Long id, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        MessageModel message = messageRepository.findById(id).orElseThrow(() -> new MessageNotFoundException(id));

        message.setPinned(false);

        try {
            // don't  need to update in conversation repository
            messageRepository.save(message);
            return ResponseEntity.status(HttpStatus.OK).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
        }
    }

    @PatchMapping("{conversationId}/markRead")
    public ResponseEntity<?> markMessageRead(@PathVariable("conversationId") long conversationId, @RequestBody Map<String, List<Long>> body, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        List<Long> messageIdToMark = body.get("messageIds");
        for (Long id : messageIdToMark) {
            messageRepository.markMessageRead(conversationId, id, System.currentTimeMillis());
        }

        return ResponseEntity.ok().build();
    }

    @GetMapping("unReadMessageIds")
    public ResponseEntity<?> getAllUnReadMessageIds(@RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        String fullnameId = jwtUtil.extractFullnameId(newToken);
        String[] splitFnId = fullnameId.split("#");

        List<Object[]> data = messageRepository.findUnReadMessagesByUserId(Long.valueOf(splitFnId[1]));
        List<UnReadMessagesDto> unreadMessages = data.stream()
                .map(row -> new UnReadMessagesDto(
                        ((Number) row[0]).longValue(),
                        Arrays.asList((Long[]) row[1])
                ))
                .toList();
        return ResponseEntity.ok(unreadMessages);
    }

    @DeleteMapping("{conversationId}/messageId/{id}") // delete a message in a conversation
    public ResponseEntity<?> deleteAMessage(@PathVariable("conversationId") long conversationId, @PathVariable("id") Long id, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        messageRepository.deleteById(id);

        return ResponseEntity.status(HttpStatus.OK).build();
    }


    @PostMapping(value = "{conversationId}", consumes = "application/json") // add a message to the conversation
    ResponseEntity<?> addAMessage(@RequestBody MessageDto message, @PathVariable long conversationId, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        MessageModel newMessage = new MessageModel(
                message.getSenderId(),
                message.getTimestamp(),
                message.getContent(),
                message.getAttachments(),
                message.getSentAt(),
                message.isPinned(),
                MessageStatus.valueOf(message.getStatus()),
                MessageType.valueOf(message.getType())
        );

        Optional<ConversationModel> conversationModel = conversationRepository.findById(conversationId);
        if (conversationModel.isEmpty()) {
            return ResponseEntity.status(404).body("Conversation not found");
        }

        ConversationModel conversation = conversationModel.get();
        newMessage.setConversation(conversation);
        conversation.addMessage(newMessage);
        conversationRepository.save(conversation);

        Pageable pageable = PageRequest.of(0, 1);
        List<MessageModel> getLatestMessage = conversationRepository.findLatestMessagesByConversationId(conversationId, pageable);
        if (getLatestMessage.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
        }

        MessageModel latestMessage = getLatestMessage.get(0);

        EntityModel<MessageModel> messageModel = EntityModel.of(latestMessage,
                WebMvcLinkBuilder.linkTo(methodOn(MessageController.class).oneMessage(conversationId, latestMessage.getId(), token)).withSelfRel(),
                linkTo(methodOn(MessageController.class).allMessages(conversationId, token)).withRel("messages"));

        return ResponseEntity
                .created(messageModel.getRequiredLink(IanaLinkRelations.SELF).toUri())
                .body(messageModel);
    }

    private String returnBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }
}
