package com.nexora.controller;

import com.nexora.dto.request.InventoryAdjustmentRequest;
import com.nexora.dto.response.ApiResponse;
import com.nexora.service.InventoryService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryController {

  private final InventoryService service;

  public InventoryController(InventoryService s) {
    service = s;
  }

  @GetMapping("/{productId}")
  public ApiResponse<?> get(@PathVariable Long productId) {
    return ApiResponse.ok("Inventory retrieved", service.get(productId));
  }

  @PostMapping("/adjustments")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> adjust(
    @Valid @RequestBody InventoryAdjustmentRequest r,
    Authentication a
  ) {
    return ApiResponse.ok("Inventory adjusted", service.adjust(r, a.getName()));
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> list(
    @RequestParam(defaultValue = "") String search,
    org.springframework.data.domain.Pageable page
  ) {
    return ApiResponse.ok(
      "Inventory",
      com.nexora.dto.response.PageResponse.from(service.list(search, page))
    );
  }
}
