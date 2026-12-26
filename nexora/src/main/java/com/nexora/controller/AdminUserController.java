package com.nexora.controller;

import com.nexora.dto.request.StaffUserRequest;
import com.nexora.dto.response.ApiResponse;
import com.nexora.entity.AppUser;
import com.nexora.enums.RoleName;
import com.nexora.exception.BusinessExceptions;
import com.nexora.repository.UserRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/admin/users")
@PreAuthorize("hasRole('ADMIN')")
public class AdminUserController {

  private final com.nexora.service.AdminUserService service;

  public AdminUserController(com.nexora.service.AdminUserService s) {
    service = s;
  }

  @PostMapping
  public ApiResponse<?> createStaff(@Valid @RequestBody StaffUserRequest r) {
    return service.createStaff(r);
  }

  @GetMapping
  public ApiResponse<?> list() {
    return service.list();
  }
}
