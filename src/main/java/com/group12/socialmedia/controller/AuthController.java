package com.group12.socialmedia.controller;

import com.group12.socialmedia.dto.LoginDto;
import com.group12.socialmedia.dto.UserRegistrationDto;
import com.group12.socialmedia.model.User;
import com.group12.socialmedia.service.AuthService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpSession;

import java.util.HashMap;
import java.util.Map;

@Controller
public class AuthController {
    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @GetMapping("/register")
    public String showRegistrationForm() {
        return "register";
    }

    @GetMapping("/login")
    public String showLoginForm() {
        return "login";
    }

    @PostMapping("/api/register")
    public ResponseEntity<Map<String, String>> processRegistration(@RequestBody UserRegistrationDto dto) {
        Map<String, String> response = new HashMap<>();

        if (authService.isEmailTaken(dto.getEmail())) {
            response.put("error", "That email is already registered! Please log in.");
            return ResponseEntity.badRequest().body(response);
        }
        authService.RegisterNewUser(dto);
        response.put("success", "Account created successfully! Redirecting...");
        return ResponseEntity.ok(response);
    }

    @PostMapping("/api/login")
    public ResponseEntity<Map<String, String>> processLogin(@RequestBody LoginDto loginDto, HttpSession session) {
        Map<String, String> response = new HashMap<>();

        User authenticatedUser = authService.authenticateUser(loginDto.getEmail(), loginDto.getPassword());

        if (authenticatedUser == null) {
            response.put("error", "Invalid email or password.");
            return ResponseEntity.status(401).body(response);
        }
        
        session.setAttribute("userEmail", authenticatedUser.getEmail());
        
        response.put("success", "Login successful!");
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/api/logout")
    public ResponseEntity<Map<String, String>> logout(HttpSession session) {
        session.invalidate();
        Map<String, String> response = new HashMap<>();
        response.put("success", "Logged out successfully!");
        return ResponseEntity.ok(response);
    }
}
