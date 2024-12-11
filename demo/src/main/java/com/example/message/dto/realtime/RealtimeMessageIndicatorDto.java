package com.example.message.dto.realtime;

import com.example.message.dto.MessageDto;
import com.example.message.model.MessageModel;

public class RealtimeMessageIndicatorDto {
    private MessageModel messageModel;
    private Long recipientId;

    public RealtimeMessageIndicatorDto(MessageModel messageModel, Long recipientId) {
        this.messageModel = messageModel;
        this.recipientId = recipientId;
    }

    public MessageModel getMessageModel() {
        return messageModel;
    }

    public void setMessageModel(MessageModel messageModel) {
        this.messageModel = messageModel;
    }

    public Long getRecipientId() {
        return recipientId;
    }

    public void setRecipientId(Long recipientId) {
        this.recipientId = recipientId;
    }
}
