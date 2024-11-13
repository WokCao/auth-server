package com.example.message.model;

import jakarta.persistence.*;

@Entity
@Table(name = "conversations")
public class ConversationModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column(nullable = false)
    private String lastMessage;
    @Column(nullable = false)
    private Long sentAt;
    @Column
    private String profilePic;
    @Column
    private boolean status;
    @Column
    private boolean isYour;
    @Column(nullable = false)
    private int type;

    public ConversationModel() {
    }

    public ConversationModel(String name, String lastMessage, Long sentAt, String profilePic, boolean status, boolean isYour, int type) {
        this.name = name;
        this.lastMessage = lastMessage;
        this.sentAt = sentAt;
        this.profilePic = profilePic;
        this.status = status;
        this.isYour = isYour;
        this.type = type;
    }

    public int getType() {
        return type;
    }

    public void setType(int type) {
        this.type = type;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getLastMessage() {
        return lastMessage;
    }

    public void setLastMessage(String lastMessage) {
        this.lastMessage = lastMessage;
    }

    public Long getSentAt() {
        return sentAt;
    }

    public void setSentAt(Long sentAt) {
        this.sentAt = sentAt;
    }

    public String getProfilePic() {
        return profilePic;
    }

    public void setProfilePic(String profilePic) {
        this.profilePic = profilePic;
    }

    public boolean isStatus() {
        return status;
    }

    public void setStatus(boolean status) {
        this.status = status;
    }

    public boolean isYour() {
        return isYour;
    }

    public void setYour(boolean your) {
        isYour = your;
    }
}
