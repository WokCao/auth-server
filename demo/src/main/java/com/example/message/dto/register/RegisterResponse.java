package com.example.message.dto.register;

public class RegisterResponse {
    private String message;
    private String username;
    private long id;

    public RegisterResponse(String message, String username, long id) {
        this.message = message;
        this.username = username;
        this.id = id;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }
}
