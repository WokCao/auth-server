package com.example.message.controller;

import com.example.message.config.RedisConfig;
import com.example.message.dto.GoogleUserDto;
import com.example.message.dto.login.AuthResponse;
import com.example.message.dto.login.LoginRequest;
import com.example.message.dto.register.RegisterRequest;
import com.example.message.util.JwtUtil;
import com.example.message.model.UserModel;
import com.example.message.repository.UserRepository;
import com.example.message.util.ParseGoogleUser;
import com.example.message.util.TokenService;
import com.sun.tools.jconsole.JConsoleContext;
import com.sun.tools.jconsole.JConsolePlugin;
import org.apache.coyote.Response;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.client.RestTemplate;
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
    @Autowired
    private TokenService tokenService;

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
            String accessToken = jwtUtil.generateAccessToken(user.getFullname(), "Normal", user.getId(), user.getEmail());
            String refreshToken = jwtUtil.generateRefreshToken(user.getFullname(), "Normal", user.getId(), user.getEmail());

            // Save token to Redis
            tokenService.saveToken(user.getFullname() + "#" + user.getId(), accessToken, 5 * 60);

            return ResponseEntity.ok().body(new AuthResponse(accessToken, refreshToken, user.getFullname(), user.getId()));
        }
        return ResponseEntity.badRequest().body("Invalid email or incorrect password");
    }

    @PostMapping(value = "loginWithGoogle", consumes = "application/json")
    public ResponseEntity<?> authenticateUserViaGoogle(@RequestBody Map<String, String> accessTokenObj) {
        try {
            String accessToken = accessTokenObj.get("token");
            // Validate the Google access token first
            String tokenVerificationUrl = "https://oauth2.googleapis.com/tokeninfo?access_token=" + accessToken;
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> verificationResponse = restTemplate.getForEntity(tokenVerificationUrl, String.class);

            if (!verificationResponse.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Google access token.");
            }

            // Make a request to get user info
            String userInfoUrl = "https://www.googleapis.com/oauth2/v3/userinfo";
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> userInfoResponse = restTemplate.exchange(
                    userInfoUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (userInfoResponse.getStatusCode().is2xxSuccessful()) {
                // Parse and process the user info
                String userInfo = userInfoResponse.getBody();
                GoogleUserDto data = ParseGoogleUser.parseGoogleUser(userInfo);
                assert data != null;

                Optional<UserModel> userModelOptional = userRepository.findByEmail(data.getEmail());
                if (userModelOptional.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND).body("The email hasn't been registered yet. Please sign up first");
                } else {
                    UserModel user = userModelOptional.get();
                    user.setStatus(true);
                    userRepository.save(user);

                    // Generate JWT token
                    String appAccessToken = jwtUtil.generateAccessToken(user.getFullname(), "Normal", user.getId(), user.getEmail());
                    String refreshToken = jwtUtil.generateRefreshToken(user.getFullname(), "Normal", user.getId(), user.getEmail());

                    // Save token to Redis
                    tokenService.saveToken(user.getFullname() + "#" + user.getId(), accessToken, 5 * 60);

                    return ResponseEntity.ok().body(new AuthResponse(appAccessToken, refreshToken, user.getFullname(), user.getId()));
                }
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unable to fetch user info.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + e.getMessage());
        }
    }

    @PostMapping(value = "signUpWithGoogle", consumes = "application/json")
    public ResponseEntity<?> registerUserViaGoogle(@RequestBody Map<String, String> accessTokenObj) {
        try {
            String accessToken = accessTokenObj.get("token");
            // Validate the Google access token first
            String tokenVerificationUrl = "https://oauth2.googleapis.com/tokeninfo?access_token=" + accessToken;
            RestTemplate restTemplate = new RestTemplate();
            ResponseEntity<String> verificationResponse = restTemplate.getForEntity(tokenVerificationUrl, String.class);

            if (!verificationResponse.getStatusCode().is2xxSuccessful()) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Invalid Google access token.");
            }

            // Make a request to get user info
            String userInfoUrl = "https://www.googleapis.com/oauth2/v3/userinfo";
            HttpHeaders headers = new HttpHeaders();
            headers.set("Authorization", "Bearer " + accessToken);
            HttpEntity<String> entity = new HttpEntity<>(headers);

            ResponseEntity<String> userInfoResponse = restTemplate.exchange(
                    userInfoUrl,
                    HttpMethod.GET,
                    entity,
                    String.class
            );

            if (userInfoResponse.getStatusCode().is2xxSuccessful()) {
                // Parse and process the user info
                String userInfo = userInfoResponse.getBody();
                GoogleUserDto data = ParseGoogleUser.parseGoogleUser(userInfo);
                assert data != null;

                // Validate email before creating
                Optional<UserModel> userModelOptional = userRepository.findByEmail(data.getEmail());
                if (userModelOptional.isPresent())  return ResponseEntity.status(HttpStatus.CONFLICT).body("This email has been used. Please login or try another email");

                UserModel userModel = new UserModel(data.getEmail(), data.getName(), null, false);
                userModel.setAvatar(data.getPicture());

                userRepository.save(userModel);

                return ResponseEntity.status(HttpStatus.CREATED).body("Successfully created");
            } else {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Unable to fetch user info.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("An error occurred: " + e.getMessage());
        }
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