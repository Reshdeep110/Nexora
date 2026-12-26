package com.nexora.dto.request;

import jakarta.validation.constraints.*;

public record InventoryAdjustmentRequest(
  @NotNull @Positive Long productId,
  @NotNull @Min(-1000000) @Max(1000000) Integer quantityDelta,
  @NotBlank @Size(max = 300) String reason
) {}
