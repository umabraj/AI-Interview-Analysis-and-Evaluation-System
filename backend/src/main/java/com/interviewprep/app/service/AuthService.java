package com.interviewprep.app.service;

import com.interviewprep.app.dto.AuthDtos.AuthResponse;
import com.interviewprep.app.dto.AuthDtos.LoginRequest;
import com.interviewprep.app.dto.AuthDtos.RegisterRequest;
import com.interviewprep.app.entity.Role;
import com.interviewprep.app.entity.User;
import com.interviewprep.app.repository.UserRepository;
import com.interviewprep.app.security.JwtService;
import com.interviewprep.app.security.UserPrincipal;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.Locale;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        String name = normalizeName(request.name());
        String email = normalizeEmail(request.email());
        String password = request.password() == null ? "" : request.password();
        validateRegistration(name, email, password);

        if (userRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("Email is already registered");
        }
        Role role = userRepository.count() == 0 ? Role.ADMIN : Role.USER;
        User user = new User();
        user.name = name;
        user.email = email;
        user.password = passwordEncoder.encode(password);
        user.role = role;
        user.createdAt = Instant.now();
        User saved;
        try {
            saved = userRepository.save(user);
        } catch (DataIntegrityViolationException ex) {
            throw new IllegalArgumentException("Email is already registered");
        }
        String token = jwtService.generateToken(new UserPrincipal(saved));
        return new AuthResponse(token, saved.id, saved.name, saved.email, saved.role);
    }

    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request.email());
        String password = request.password() == null ? "" : request.password();
        if (email.isBlank()) throw new IllegalArgumentException("Email is required");
        if (password.isBlank()) throw new IllegalArgumentException("Password is required");

        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(email, password));
        User user = userRepository.findByEmailIgnoreCase(email).orElseThrow();
        String token = jwtService.generateToken(new UserPrincipal(user));
        return new AuthResponse(token, user.id, user.name, user.email, user.role);
    }

    private void validateRegistration(String name, String email, String password) {
        if (name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (password.isBlank()) {
            throw new IllegalArgumentException("Password is required");
        }
        if (password.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters");
        }
        if (password.length() > 72) {
            throw new IllegalArgumentException("Password is too long");
        }
    }

    private String normalizeEmail(String email) {
        if (email == null) return "";
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private String normalizeName(String name) {
        if (name == null) return "";
        return name.trim().replaceAll("\\s+", " ");
    }
}
