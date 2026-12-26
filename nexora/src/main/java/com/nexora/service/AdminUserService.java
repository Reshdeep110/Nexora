package com.nexora.service;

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

@org.springframework.stereotype.Service
@org.springframework.transaction.annotation.Transactional
public class AdminUserService {

  private final UserRepository users;
  private final PasswordEncoder encoder;

  public AdminUserService(UserRepository u, PasswordEncoder e) {
    users = u;
    encoder = e;
  }

  public ApiResponse<?> createStaff(StaffUserRequest r) {
    if (r.role() == RoleName.CUSTOMER) throw new IllegalArgumentException(
      "Use public customer registration for CUSTOMER accounts"
    );
    if (
      users.existsByEmailIgnoreCase(r.email())
    ) throw new BusinessExceptions.Conflict("Email is already registered");
    var u = users.save(
      new AppUser(
        r.fullName(),
        r.email(),
        encoder.encode(r.password()),
        r.role()
      )
    );
    return ApiResponse.ok(
      "Staff account created",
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

  public ApiResponse<?> list() {
    return ApiResponse.ok(
      "Staff",
      users
        .findByRoleNot(RoleName.CUSTOMER)
        .stream()
        .map(u ->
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
        )
        .toList()
    );
  }
}
