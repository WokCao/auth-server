package com.example.message.error.exception;

public class MessageNotFoundException extends RuntimeException {

    public MessageNotFoundException(Long id) {
        super("Could not find message " + id);
    }
}

