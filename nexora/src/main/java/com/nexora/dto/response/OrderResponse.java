package com.nexora.dto.response;

import com.nexora.entity.*;
import com.nexora.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

public record OrderResponse(
  Long id,
  OrderStatus status,
  BigDecimal totalAmount,
  List<Line> items,
  Instant createdAt,
  Long customerId,
  String customerName
) {
  public record Line(
    Long productId,
    String sku,
    String productName,
    int quantity,
    BigDecimal unitPrice,
    BigDecimal lineTotal
  ) {}

  public static OrderResponse from(CustomerOrder o) {
    return new OrderResponse(
      o.getId(),
      o.getStatus(),
      o.getTotalAmount(),
      o
        .getItems()
        .stream()
        .map(i ->
          new Line(
            i.getProduct().getId(),
            i.getProduct().getSku(),
            i.getProduct().getName(),
            i.getQuantity(),
            i.getUnitPrice(),
            i.getLineTotal()
          )
        )
        .toList(),
      o.getCreatedAt(),
      o.getCustomer().getId(),
      o.getCustomer().getFullName()
    );
  }
}
