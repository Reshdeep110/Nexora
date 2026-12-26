package com.nexora.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record ProductRequest(
  @NotBlank @Size(max = 60) String sku,
  @NotBlank @Size(max = 150) String name,
  @Size(max = 2000) String description,
  @Positive @NotNull Long categoryId,
  @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal unitPrice
) {}
