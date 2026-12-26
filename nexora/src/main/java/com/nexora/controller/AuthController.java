package com.nexora.controller;

import com.nexora.dto.request.*;
import com.nexora.dto.response.*;
import com.nexora.service.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

  private final AuthService service;

  public AuthController(AuthService s) {
    service = s;
  }

  @PostMapping("/register")
  public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest r) {
    return ResponseEntity.status(201).body(
      ApiResponse.ok("Account registered", service.register(r))
    );
  }

  @PostMapping("/login")
  public ApiResponse<TokenResponse> login(@Valid @RequestBody AuthRequest r) {
    return ApiResponse.ok("Login successful", service.login(r));
  }
}
