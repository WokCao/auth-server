package com.example.auth.services;

import com.example.auth.dto.LoginRequest;
import com.example.auth.dto.MeResponse;
import com.example.auth.dto.RegisterRequest;
import com.example.auth.dto.TokenResponse;
import com.example.auth.entities.RefreshToken;
import com.example.auth.entities.Role;
import com.example.auth.entities.User;
import com.example.auth.repositories.RefreshTokenRepository;
import com.example.auth.repositories.RoleRepository;
import com.example.auth.repositories.UserRepository;
import com.example.auth.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.apache.coyote.BadRequestException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepo;
    private final RoleRepository roleRepo;
    private final RefreshTokenRepository refreshRepo;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public TokenResponse register(RegisterRequest req) throws BadRequestException {
        if (userRepo.existsByEmail(req.email())) {
            throw new BadRequestException("Email already registered");
        }
        Role roleUser = roleRepo.findByName("ROLE_USER")
                .orElseGet(() -> roleRepo.save(new Role(null, "ROLE_USER")));

        User user = new User();
        user.setEmail(req.email());
        user.setPassword(passwordEncoder.encode(req.password()));
        user.setFullName(req.fullName());
        user.setRoles(Set.of(roleUser));
        userRepo.save(user);

        return issueTokensFor(user);
    }

    public TokenResponse login(LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.email(), req.password()));
        var user = userRepo.findByEmail(req.email()).orElseThrow();
        return issueTokensFor(user);
    }

    public TokenResponse refresh(String refreshToken) throws BadRequestException {
        var rt = refreshRepo.findByToken(refreshToken)
                .orElseThrow(() -> new BadRequestException("Invalid refresh token"));
        if (rt.isRevoked() || rt.getExpiresAt().isBefore(Instant.now())) {
            throw new BadRequestException("Refresh token expired or revoked");
        }
        var user = rt.getUser();
        // rotate refresh token
        rt.setRevoked(true);
        refreshRepo.save(rt);
        return issueTokensFor(user);
    }

    public void logout(String refreshToken) {
        refreshRepo.findByToken(refreshToken).ifPresent(token -> {
            token.setRevoked(true);
            refreshRepo.save(token);
        });
    }

    public MeResponse me(String email) {
        var user = userRepo.findByEmail(email).orElseThrow();
        var roleNames = user.getRoles().stream().map(Role::getName).collect(java.util.stream.Collectors.toSet());
        return new MeResponse(user.getId(), user.getEmail(), user.getFullName(), roleNames);
    }

    private TokenResponse issueTokensFor(User user) {
        var claims = java.util.Map.of(
                "roles", user.getRoles().stream().map(Role::getName).toList(),
                "uid", user.getId()
        );
        String access = jwtService.generateAccessToken(user.getEmail(), claims);
        String refresh = jwtService.generateRefreshToken(user.getEmail());

        RefreshToken rt = new RefreshToken();
        rt.setToken(refresh);
        rt.setUser(user);
        // correct expiration:
        rt.setExpiresAt(Instant.now().plusMillis(
                getRefreshExpFromConfig() // see helper below
        ));
        refreshRepo.save(rt);

        return new TokenResponse(access, refresh);
    }

    // quick helper to read from JwtService via reflection-free route:
    private long getRefreshExpFromConfig() {
        try {
            var field = JwtService.class.getDeclaredField("refreshExpMs");
            field.setAccessible(true);
            return (long) field.get(jwtService);
        } catch (Exception e) {
            return 1209600000L; // fallback 14d
        }
    }
}
