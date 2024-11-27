package com.example.message.model;

import com.example.message.enumeration.MessageStatus;
import com.example.message.enumeration.MessageType;
import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import org.springframework.hateoas.server.core.Relation;

@Entity
@Table(name = "messages")
@Relation(value = "message", collectionRelation = "messages")
public class MessageModel {
    private @Id @GeneratedValue Long id;
    private String senderId;
    // private String recipientId;
    private long timestamp;
    @Lob
    private String content;
    private boolean isRead;
    private long sentAt;
    private long deliveredAt;
    private long readAt;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private MessageStatus status;
    @JsonFormat(shape = JsonFormat.Shape.STRING)
    private MessageType type;
    @Lob
    private String text;
    @ManyToOne
    @JoinColumn(name = "conversation_id")
    @JsonBackReference
    private ConversationModel conversation;

    MessageModel() {}

    public MessageModel(String senderId, long timestamp, String content, boolean isRead, long sentAt, MessageStatus status, MessageType type, String text) {
        this.senderId = senderId;
        this.timestamp = timestamp;
        this.content = content;
        this.isRead = isRead;
        this.sentAt = sentAt;
        this.status = status;
        this.type = type;
        this.text = text;
    }

    public void setId(Long id) {
        this.id = id;
    }
    public Long getId() {
        return id;
    }

    public String getSenderId() {
        return senderId;
    }

    public void setSenderId(String senderId) {
        this.senderId = senderId;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public boolean isRead() {
        return isRead;
    }

    public void setRead(boolean read) {
        isRead = read;
    }

    public long getSentAt() {
        return sentAt;
    }

    public void setSentAt(long sentAt) {
        this.sentAt = sentAt;
    }

    public long getDeliveredAt() {
        return deliveredAt;
    }

    public void setDeliveredAt(long deliveredAt) {
        this.deliveredAt = deliveredAt;
    }

    public long getReadAt() {
        return readAt;
    }

    public void setReadAt(long readAt) {
        this.readAt = readAt;
    }

    public MessageStatus getStatus() {
        return status;
    }

    public void setStatus(MessageStatus status) {
        this.status = status;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public ConversationModel getConversation() {
        return conversation;
    }

    public void setConversation(ConversationModel conversation) {
        this.conversation = conversation;
    }

    @Override
    public String toString() {
        return senderId + " " + content + " " + text;
    }
}

