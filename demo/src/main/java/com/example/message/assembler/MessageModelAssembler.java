package com.example.message.assembler;

import com.example.message.model.MessageModel;
import com.example.message.controller.MessageController;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.RepresentationModelAssembler;
import org.springframework.hateoas.server.mvc.WebMvcLinkBuilder;
import org.springframework.stereotype.Component;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

@Component
public class MessageModelAssembler implements RepresentationModelAssembler<MessageModel, EntityModel<MessageModel>> {
    @Override
    public EntityModel<MessageModel> toModel(MessageModel message) {

        // Unconditional links to single-item resource and aggregate root

        EntityModel<MessageModel> messageModel = EntityModel.of(message,
                WebMvcLinkBuilder.linkTo(methodOn(MessageController.class).oneMessage(message.getRecipientId(), message.getId())).withSelfRel(),
                linkTo(methodOn(MessageController.class).allMessages(message.getRecipientId(), null)).withRel("messages"));


        return messageModel;
    }
}
