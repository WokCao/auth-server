package com.example.message.model;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import org.apache.catalina.User;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedList;
import java.util.List;

@Entity
@Table(name = "conversations")
public class ConversationModel {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private String name;
    @Column
    private String profilePic;
    @Column(nullable = false)
    private String type;
    @Column(nullable = false)
    private Date createdAt;
    @OneToMany(mappedBy = "conversation", cascade = {CascadeType.ALL, CascadeType.MERGE}, orphanRemoval = true)
    @JsonManagedReference
    private List<MessageModel> listMessages;
    @ManyToMany
    @JoinTable(
            name = "conversation_members",
            joinColumns = @JoinColumn(name = "conversation_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<UserModel> listMembers;

    public ConversationModel() {

    }

    public ConversationModel(String name, String profilePic, String type) {
        this.name = name;
        this.profilePic = profilePic;
        this.type = type;
        this.listMembers = new ArrayList<>();
        this.listMessages = new LinkedList<>();
        this.createdAt = new Date();
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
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

    public String getProfilePic() {
        return profilePic;
    }

    public void setProfilePic(String profilePic) {
        this.profilePic = profilePic;
    }

    public List<MessageModel> getListMessages() {
        return listMessages;
    }

    public void setListMessages(List<MessageModel> listMessages) {
        this.listMessages = listMessages;
    }

    public List<UserModel> getListMembers() {
        return listMembers;
    }

    public void setListMembers(List<UserModel> listMembers) {
        this.listMembers = listMembers;
    }

    public void addMessage(MessageModel message) {
        this.listMessages.add(message);
    }

    public void removeMessage(MessageModel message) {
        this.listMessages.remove(message);
    }

    public void addMember(UserModel user) {
        this.listMembers.add(user);
    }

    public void removeMember(UserModel user) {
        this.listMembers.remove(user);
    }
}
