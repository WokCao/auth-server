package com.example.message.controller;

import com.example.message.dto.login.AuthResponse;
import com.example.message.dto.login.LoginRequest;
import com.example.message.dto.register.RegisterRequest;
import com.example.message.util.JwtUtil;
import com.example.message.model.UserModel;
import com.example.message.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping(value = "register", consumes = "application/json")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent())  return ResponseEntity.badRequest().body("Email is already in use!");

        UserModel user = new UserModel();
        user.setEmail(registerRequest.getEmail());
        user.setFullname(registerRequest.getFullname());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setStatus(false);

        try {
            UserModel response = userRepository.save(user);
            URI location = ServletUriComponentsBuilder
                    .fromCurrentRequest()
                    .path("/{id}")
                    .buildAndExpand(response.getId())
                    .toUri();
            return ResponseEntity.created(location).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
        }
    }

    @PostMapping(value = "login", consumes = "application/json")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Optional<UserModel> userOpt = userRepository.findByEmail(loginRequest.getEmail());
        if (userOpt.isPresent() &&
                passwordEncoder.matches(loginRequest.getPassword(), userOpt.get().getPassword())) {

            UserModel user = userOpt.get();
            user.setStatus(true);
            userRepository.save(user);

            // Generate JWT token
            String accessToken = jwtUtil.generateAccessToken(userOpt.get().getFullname(), "Normal", userOpt.get().getId(), userOpt.get().getEmail());
            String refreshToken = jwtUtil.generateRefreshToken(userOpt.get().getFullname(), "Normal", userOpt.get().getId(), userOpt.get().getEmail());
            return ResponseEntity.ok().body(new AuthResponse(accessToken, refreshToken, user.getFullname(), user.getId()));
        }
        return ResponseEntity.badRequest().body("Invalid email or incorrect password");
    }

    @PostMapping(value = "refresh-token", consumes = "application/json")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, Object> tokenRequest) {
        String refreshToken = (String) tokenRequest.get("refreshToken");

//        if (jwtUtil.validateToken(refreshToken)) {
//            String username = jwtUtil.extractUsername(refreshToken);
//            String newAccessToken = jwtUtil.generateAccessToken(username);
//            return ResponseEntity.ok(new TokenResponse(newAccessToken));
//        }
//        return ResponseEntity.badRequest().body("Invalid refresh token");
        return null;
    }
}