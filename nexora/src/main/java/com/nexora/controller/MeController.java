package com.nexora.controller;

import com.nexora.dto.response.ApiResponse;
import com.nexora.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/users")
public class MeController {

  private final UserRepository users;

  public MeController(UserRepository u) {
    users = u;
  }

  @GetMapping("/me")
  public ApiResponse<?> me(Authentication a) {
    var u = users.findByEmailIgnoreCase(a.getName()).orElseThrow();
    return ApiResponse.ok(
      "Authenticated user",
      java.util.Map.of(
        "id",
        u.getId(),
        "fullName",
        u.getFullName(),
        "email",
        u.getEmail(),
        "role",
        u.getRole().name()
      )
    );
  }
}
