package com.nexora.controller;

import com.nexora.dto.response.ApiResponse;
import com.nexora.repository.StockMovementRepository;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/inventory/{productId}/movements")
@PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
public class StockMovementController {

  private final StockMovementRepository movements;

  public StockMovementController(StockMovementRepository m) {
    movements = m;
  }

  @GetMapping
  public ApiResponse<?> history(@PathVariable Long productId) {
    return ApiResponse.ok(
      "Stock movements retrieved",
      movements
        .findTop100ByProductIdOrderByCreatedAtDesc(productId)
        .stream()
        .map(m ->
          java.util.Map.of(
            "id",
            m.getId(),
            "quantityDelta",
            m.getQuantityDelta(),
            "reason",
            m.getReason(),
            "createdAt",
            m.getCreatedAt()
          )
        )
        .toList()
    );
  }
}
