package com.example.message.controller;

import com.example.message.model.UserModel;
import com.example.message.repository.UserRepository;
import com.example.message.util.JwtUtil;
import org.apache.catalina.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.swing.text.html.Option;
import java.util.Optional;

@RestController
@RequestMapping("api/v1/users")
public class UserController {
    @Autowired
    private JwtUtil jwtUtil;
    @Autowired
    private UserRepository userRepository;

    @GetMapping("/user")
    public ResponseEntity<?> getUser(@RequestHeader("Authorization") String token) {
        if (!isTokenValid(token)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid or expired token");
        }

        String newToken = returnBearer(token);
        String fullnameId = jwtUtil.extractFullnameId(newToken);
        String[] splitFnId = fullnameId.split("#");

        Optional<UserModel> userModelOptional = userRepository.findById(Long.valueOf(splitFnId[1]));
        if (userModelOptional.isPresent()) {
            UserModel userModel = userModelOptional.get();
            return ResponseEntity.ok(userModel);
        }

        return ResponseEntity.notFound().build();
    }

    private boolean isTokenValid(String token) {
        token = returnBearer(token);
        return jwtUtil.validateToken(token);
    }

    private String returnBearer(String token) {
        if (token != null && token.startsWith("Bearer ")) {
            return token.substring(7);
        }
        return null;
    }

}
