package com.nexora.dto.request;

import jakarta.validation.constraints.*;

public record RegisterRequest(
  @NotBlank @Size(max = 120) String fullName,
  @NotBlank @Size(max = 255) @Email String email,
  @NotBlank @Size(min = 8, max = 72) String password
) {
  @com.fasterxml.jackson.annotation.JsonIgnore
  @AssertTrue(message = "Password must fit in 72 UTF-8 bytes")
  public boolean isPasswordLengthValid() {
    return (
      password == null ||
      password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length <= 72
    );
  }
}
