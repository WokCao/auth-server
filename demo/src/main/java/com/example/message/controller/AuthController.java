package com.example.message.controller;

import com.example.message.dto.login.AuthResponse;
import com.example.message.dto.login.LoginRequest;
import com.example.message.dto.login.TokenResponse;
import com.example.message.dto.register.RegisterRequest;
import com.example.message.dto.register.RegisterResponse;
import com.example.message.util.JwtUtil;
import com.example.message.model.UserModel;
import com.example.message.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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

    @PostMapping("register")
    public ResponseEntity<?> registerUser(@RequestBody RegisterRequest registerRequest) {
        if (userRepository.findByEmail(registerRequest.getEmail()).isPresent() ||
                userRepository.findByUsername(registerRequest.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().body("Error: Email or Username is already in use!");
        }

        UserModel user = new UserModel();
        user.setEmail(registerRequest.getEmail());
        user.setUsername(registerRequest.getUsername());
        user.setPassword(passwordEncoder.encode(registerRequest.getPassword()));
        user.setStatus(false);

        UserModel response = userRepository.save(user);
        return ResponseEntity.ok().body(new RegisterResponse("Successfully", response.getUsername(), response.getId()));
    }

    @PostMapping("login")
    public ResponseEntity<?> authenticateUser(@RequestBody LoginRequest loginRequest) {
        Optional<UserModel> userOpt = userRepository.findByEmail(loginRequest.getEmail());
        if (userOpt.isPresent() &&
                passwordEncoder.matches(loginRequest.getPassword(), userOpt.get().getPassword())) {

            UserModel user = userOpt.get();
            user.setStatus(true);
            userRepository.save(user);

            // Generate JWT token
            String accessToken = jwtUtil.generateAccessToken(userOpt.get().getUsername());
            String refreshToken = jwtUtil.generateRefreshToken(userOpt.get().getUsername());
            return ResponseEntity.ok().body(new AuthResponse(accessToken, refreshToken, user.getUsername()));
        }
        return ResponseEntity.status(401).body("Invalid username or password");
    }

    @PostMapping("refresh-token")
    public ResponseEntity<?> refreshToken(@RequestBody Map<String, Object> tokenRequest) {
        String refreshToken = (String) tokenRequest.get("refreshToken");

        if (jwtUtil.validateToken(refreshToken)) {
            String username = jwtUtil.extractUsername(refreshToken);
            String newAccessToken = jwtUtil.generateAccessToken(username);
            return ResponseEntity.ok(new TokenResponse(newAccessToken));
        }
        return ResponseEntity.status(401).body("Invalid refresh token");
    }
}