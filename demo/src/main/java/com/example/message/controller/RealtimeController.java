package com.example.message.controller;

import com.example.message.dto.realtime.RealtimeMessageIndicatorDto;
import com.example.message.dto.realtime.TypingIndicatorDto;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestBody;

@Controller
public class RealtimeController {
    private final SimpMessagingTemplate messagingTemplate;
    public RealtimeController(SimpMessagingTemplate messagingTemplate) {
        this.messagingTemplate = messagingTemplate;
    }
    @MessageMapping("typing")
    public void typingIndicator(@RequestBody TypingIndicatorDto typingIndicatorDto) {
         String destination = "/topic/typing/" + typingIndicatorDto.getConversationId();
         messagingTemplate.convertAndSend(destination, typingIndicatorDto);
    }

    @MessageMapping("realtime-messages")
    public void newMessageIndicator(@RequestBody RealtimeMessageIndicatorDto realtimeMessageIndicatorDto) {
        String destination = "/topic/users/" + realtimeMessageIndicatorDto.getRecipientId() +  "/realtime-messages";
        messagingTemplate.convertAndSend(destination, realtimeMessageIndicatorDto.getMessageModel());
    }
}
