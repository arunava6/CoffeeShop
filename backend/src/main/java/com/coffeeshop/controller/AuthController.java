package com.coffeeshop.controller;

import com.coffeeshop.dto.Dto;
import com.coffeeshop.entity.User;
import com.coffeeshop.repository.UserRepository;
import com.coffeeshop.security.JwtUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;

    @PostMapping("/register")
    public ResponseEntity<Dto.AuthResponse> register(@RequestBody Dto.RegisterRequest request) {
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            return ResponseEntity.badRequest().build();
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(User.Role.valueOf(request.getRole().toUpperCase())) // Simple
                .build();

        userRepository.save(user);

        String token = jwtUtils.generateToken(user);
        return ResponseEntity.ok(new Dto.AuthResponse(token, user.getRole().name(), user.getUsername()));
    }

    @PostMapping("/login")
    public ResponseEntity<Dto.AuthResponse> login(@RequestBody Dto.AuthRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token = jwtUtils.generateToken(user);
        return ResponseEntity.ok(new Dto.AuthResponse(token, user.getRole().name(), user.getUsername()));
    }

    @PostMapping("/guest")
    public ResponseEntity<Dto.AuthResponse> guestLogin(@RequestBody java.util.Map<String, String> request) {
        String username = request.get("username");
        if (username == null || username.trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        User user = userRepository.findByUsername(username).orElse(null);

        if (user != null) {
            // User exists
            if (user.getRole() != User.Role.CUSTOMER) {
                // Admin/Barista must use password login
                return ResponseEntity.status(403).build(); // Forbidden, use password login
            }
        } else {
            // Create new Guest Customer
            user = User.builder()
                    .username(username)
                    .password(passwordEncoder.encode("guest_password")) // Dummy password
                    .role(User.Role.CUSTOMER)
                    .build();
            userRepository.save(user);
        }

        String token = jwtUtils.generateToken(user);
        return ResponseEntity.ok(new Dto.AuthResponse(token, user.getRole().name(), user.getUsername()));
    }
}
