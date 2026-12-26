package com.nexora.dto.response;

import com.nexora.entity.Product;
import java.math.BigDecimal;
import java.time.Instant;

public record ProductResponse(
  Long id,
  String sku,
  String name,
  String description,
  String category,
  BigDecimal unitPrice,
  boolean active,
  Instant createdAt,
  Instant updatedAt,
  Long categoryId
) {
  public static ProductResponse from(Product p) {
    return new ProductResponse(
      p.getId(),
      p.getSku(),
      p.getName(),
      p.getDescription(),
      p.getCategory().getName(),
      p.getUnitPrice(),
      p.isActive(),
      p.getCreatedAt(),
      p.getUpdatedAt(),
      p.getCategory().getId()
    );
  }
}
