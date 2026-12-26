package com.nexora.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CustomerRequest(
  @NotBlank @Size(max = 120) String fullName,
  @Size(max = 40) String phone
) {}
