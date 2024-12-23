package com.example.message.dto.realtime;

import com.example.message.model.MessageModel;

public class ConversationDto {
    private MessageModel messageModel;
    private Long conversationId;

    ConversationDto(MessageModel messageModel, Long conversationId) {
        this.messageModel = messageModel;
        this.conversationId = conversationId;
    }

    public MessageModel getMessageModel() {
        return messageModel;
    }

    public void setMessageModel(MessageModel messageModel) {
        this.messageModel = messageModel;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }
}
