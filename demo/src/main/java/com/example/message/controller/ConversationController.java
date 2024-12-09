package com.example.message.controller;

import com.example.message.model.ConversationModel;
import com.example.message.model.MessageModel;
import com.example.message.model.UserModel;
import com.example.message.repository.ConversationRepository;
import com.example.message.repository.MessageRepository;
import com.example.message.repository.UserRepository;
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

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@RestController
@RequestMapping("/api/v1/conversations")
public class ConversationController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private ConversationRepository conversationRepository;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("{type}")
    public ResponseEntity<?> getAllConversations(@PathVariable("type") String type, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        if (!type.equals("individuals") && !type.equals("groups")) {
            return ResponseEntity.badRequest().body("Invalid type. Must be 'individuals' or 'groups'.");
        }

        String fullnameId = jwtUtil.extractFullnameId(newToken);
        String[] splitFnId = fullnameId.split("#");

        List<ConversationModel> conversations = conversationRepository.findByType(type);
        conversations = conversations.stream().filter(
                conversationModel -> conversationModel.getListMembers().stream().anyMatch(member -> Objects.equals(member.getId(), Long.valueOf(splitFnId[1])))
        ).collect(Collectors.toList());

        Pageable pageable = PageRequest.of(0, 1);
        for (ConversationModel conversation : conversations) {
            List<MessageModel> latestMessages = conversationRepository.findLatestMessagesByConversationId(conversation.getId(), pageable);
            conversation.setListMessages(latestMessages);
        }

        List<EntityModel<ConversationModel>> conversationModelEntityModel = conversations.stream().map(conversation -> EntityModel.of(conversation, linkTo(methodOn(MessageController.class).allMessages(conversation.getId(), token)).withSelfRel(), WebMvcLinkBuilder.linkTo(methodOn(ConversationController.class).getAllConversations(type, token)).withRel("conversations"))).toList();

        return ResponseEntity.ok(CollectionModel.of(conversationModelEntityModel, linkTo(methodOn(ConversationController.class).getAllConversations(type, token)).withSelfRel()));
    }

    @DeleteMapping("{conversationId}")
    public ResponseEntity<?> deleteAConversation(@PathVariable("conversationId") long conversationId, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        conversationRepository.deleteById(conversationId);

        return ResponseEntity.status(HttpStatus.OK).build();
    }

    @GetMapping("newchats")
    public ResponseEntity<?> getNewConversations(@RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        String fullnameId = jwtUtil.extractFullnameId(newToken);
        String[] splitFnId = fullnameId.split("#");

        List<UserModel> users = userRepository.findAll();
        List<ConversationModel> conversations = conversationRepository.findAll();
        users = users.stream().filter(
                user -> conversations.stream().filter(
                            conversation -> conversation.getListMembers().stream()
                                    .anyMatch(member -> Objects.equals(member.getId(), Long.valueOf(splitFnId[1]))) 
                                    && conversation.getListMembers().stream()
                                    .anyMatch(member -> Objects.equals(member.getId(), user.getId()))
                    ).count() == 0L && !Objects.equals(user.getId(), Long.valueOf(splitFnId[1]))
        ).collect(Collectors.toList());

        return ResponseEntity.ok(users);
    }

    @PostMapping("createchat")
    public ResponseEntity<?> createANewConversation(@RequestBody Map<String, Long> request, @RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        String fullnameId = jwtUtil.extractFullnameId(newToken);
        String[] splitFnId = fullnameId.split("#");

        ConversationModel conversationModel = new ConversationModel("Unknown", "https://www.screengeek.net/wp-content/uploads/2017/09/indominus-rex-jurassic-world.jpg", "individuals");
        Optional<UserModel> currentUser = userRepository.findById(Long.valueOf(splitFnId[1]));
        Optional<UserModel> recipientUser = userRepository.findById(request.get("recipientId"));

        if (currentUser.isPresent() && recipientUser.isPresent()) {
            conversationModel.addMember(currentUser.get());
            conversationModel.addMember(recipientUser.get());
        }

        conversationModel = conversationRepository.save(conversationModel);
        EntityModel<ConversationModel> conversationModelEntityModel = EntityModel.of(conversationModel, WebMvcLinkBuilder.linkTo(methodOn(MessageController.class).allMessages(conversationModel.getId(), token)).withSelfRel(), WebMvcLinkBuilder.linkTo(methodOn(ConversationController.class).getAllConversations("individuals", token)).withRel("conversations"));

        return ResponseEntity.created(conversationModelEntityModel.getRequiredLink(IanaLinkRelations.SELF).toUri()).body(conversationModelEntityModel);
    }

    private String returnBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }

}
