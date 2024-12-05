package com.example.message.util;

import com.example.message.dto.GoogleUserDto;
import com.fasterxml.jackson.databind.ObjectMapper;

public class ParseGoogleUser {
    public static GoogleUserDto parseGoogleUser(String userInfo) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            return objectMapper.readValue(userInfo, GoogleUserDto.class);
        } catch (Exception e) {
            return null;
        }
    }
}
