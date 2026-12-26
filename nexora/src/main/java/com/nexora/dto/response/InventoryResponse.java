package com.nexora.dto.response;

import com.nexora.entity.Inventory;

public record InventoryResponse(
  Long productId,
  String sku,
  String productName,
  int availableQuantity
) {
  public static InventoryResponse from(Inventory i) {
    return new InventoryResponse(
      i.getProduct().getId(),
      i.getProduct().getSku(),
      i.getProduct().getName(),
      i.getQuantity()
    );
  }
}
