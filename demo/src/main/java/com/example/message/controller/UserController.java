package com.example.message.controller;

import com.example.message.model.UserModel;
import com.example.message.repository.UserRepository;
import com.example.message.util.JwtUtil;
import com.example.message.util.TokenService;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.Option;
import java.util.Objects;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/users")
public class UserController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private TokenService tokenService;

    @GetMapping("user")
    public ResponseEntity<?> getUser(@RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        String fullnameId = jwtUtil.extractFullnameId(newToken);
        String[] splitFnId = fullnameId.split("#");

        Optional<UserModel> userModelOptional = userRepository.findById(Long.valueOf(splitFnId[1]));
        if (userModelOptional.isPresent()) {
            UserModel userModel = userModelOptional.get();
            return ResponseEntity.ok(userModel);
        }

        return ResponseEntity.notFound().build();
    }

    @GetMapping("logout")
    public ResponseEntity<?> logoutAccount(@RequestHeader("Authorization") String token) {
        String newToken = returnBearer(token);

        if (newToken == null || newToken.isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Authorization token is missing");
        }

        if (!jwtUtil.validateToken(newToken)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        String fullnameId = jwtUtil.extractFullnameId(newToken);
        String[] splitFnId = fullnameId.split("#");

        Optional<UserModel> userModelOptional = userRepository.findById(Long.valueOf(splitFnId[1]));
        if (userModelOptional.isPresent()) {
            long expiration = jwtUtil.extractExpiration(newToken);
            long current = System.currentTimeMillis();
            long remain = expiration - current;
            if (remain > 0) {
                // add to blacklist
                tokenService.blacklistToken(newToken, remain / 1000);
            }
            return ResponseEntity.ok("Successfully");
        } else {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unable to extract user information from token");
        }
    }

    private String returnBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }

}
