package com.example.message.dto.realtime;

public class TypingIndicatorDto {
    private Long senderId;
    private Long conversationId;
    private boolean isTyping;

    TypingIndicatorDto(Long senderId, Long conversationId, boolean isTyping) {
        this.senderId = senderId;
        this.conversationId = conversationId;
        this.isTyping = isTyping;
    }

    public Long getSenderId() {
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public boolean isTyping() {
        return isTyping;
    }

    public void setTyping(boolean typing) {
        isTyping = typing;
    }
}
