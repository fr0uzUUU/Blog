package com.blog.blog.controller;

import com.blog.blog.config.JwtService;
import com.blog.blog.model.User;
import com.blog.blog.model.dto.LoginRequest;
import com.blog.blog.model.dto.RegisterRequest;
import com.blog.blog.model.dto.TokenResponse;
import com.blog.blog.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;
    private final JwtService jwtService;

    public AuthController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest req) {
        User created = userService.register(req.username, req.email, req.password);
        return ResponseEntity.status(201).body(created.getId());
    }

    @PostMapping("/login")
    public ResponseEntity<TokenResponse> login(@Valid @RequestBody LoginRequest req) {
        User user = userService.authenticate(req.email, req.password);

        // Token
        String token = jwtService.generateAccessToken(user.getUsername());

        return ResponseEntity.ok(new TokenResponse(token));
    }
}
