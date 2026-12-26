package com.nexora.dto.request;

import jakarta.validation.constraints.*;

public record ProductPatch(
  @Size(max = 60) String sku,
  @Size(max = 150) String name,
  @Size(max = 2000) String description,
  @Positive Long categoryId,
  @Positive @Digits(integer = 10, fraction = 2) java.math.BigDecimal unitPrice
) {}
