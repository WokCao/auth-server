package com.example.message.controller;

import com.example.message.dto.realtime.TypingIndicatorDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class TypingController {
    private final SimpMessagingTemplate messagingTemplate;
    public TypingController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    @MessageMapping("typing")
    @SendTo("/topic/typing")
    public void typingIndicator(TypingIndicatorDto typingIndicatorDto) {
         String destination = "/topic/typing/" + typingIndicatorDto.getConversationId();
         messagingTemplate.convertAndSend(destination, typingIndicatorDto);
    }
}
