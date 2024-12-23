package com.example.message.dto;

import java.util.List;

public class UnReadMessagesDto {
    private Long conversationId;
    private List<Long> unReadMessageIds;
    public UnReadMessagesDto(Long conversationId, List<Long> unReadMessageIds) {
        this.conversationId = conversationId;
        this.unReadMessageIds = unReadMessageIds;
    }

    public Long getConversationId() {
        return conversationId;
    }

    public void setConversationId(Long conversationId) {
        this.conversationId = conversationId;
    }

    public List<Long> getUnReadMessageIds() {
        return unReadMessageIds;
    }

    public void setUnReadMessageIds(List<Long> unReadMessageIds) {
        this.unReadMessageIds = unReadMessageIds;
    }
}
