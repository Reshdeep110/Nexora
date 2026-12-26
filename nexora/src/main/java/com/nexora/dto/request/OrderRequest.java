package com.nexora.dto.request;

import jakarta.validation.constraints.*;
import java.util.*;

public record OrderRequest(
  @NotEmpty @Size(max = 100) List<@NotNull @jakarta.validation.Valid Item> items
) {
  public record Item(
    @Positive @NotNull Long productId,
    @NotNull @Positive @Max(1000000) Integer quantity
  ) {}
}
