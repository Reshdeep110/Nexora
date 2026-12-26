package com.nexora.dto.request;

import jakarta.validation.constraints.*;

public record NewCustomer(
  @NotBlank @Size(max = 120) String fullName,
  @NotBlank @Email @Size(max = 255) String email,
  @Size(max = 40) String phone
) {}
