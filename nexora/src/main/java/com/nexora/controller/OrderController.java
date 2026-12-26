package com.nexora.controller;

import com.nexora.dto.request.OrderRequest;
import com.nexora.dto.response.ApiResponse;
import com.nexora.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/orders")
public class OrderController {

  private final OrderService service;

  public OrderController(OrderService s) {
    service = s;
  }

  @PostMapping
  @PreAuthorize("hasRole('CUSTOMER')")
  public ResponseEntity<?> create(
    @Valid @RequestBody OrderRequest r,
    Authentication a
  ) {
    return ResponseEntity.status(201).body(
      ApiResponse.ok("Order placed", service.create(r, a.getName()))
    );
  }

  @GetMapping("/{id}")
  public ApiResponse<?> get(@PathVariable Long id, Authentication a) {
    boolean staff = a
      .getAuthorities()
      .stream()
      .anyMatch(
        x ->
          x.getAuthority().equals("ROLE_ADMIN") ||
          x.getAuthority().equals("ROLE_INVENTORY_MANAGER")
      );
    return ApiResponse.ok(
      "Order retrieved",
      service.get(id, a.getName(), staff)
    );
  }

  @PatchMapping("/{id}/status")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> changeStatus(
    @PathVariable Long id,
    @jakarta.validation.Valid @RequestBody com.nexora.dto.request.OrderStatusRequest body
  ) {
    return ApiResponse.ok(
      "Order status updated",
      service.changeStatus(id, body.status())
    );
  }

  @PostMapping("/{id}/cancellation")
  @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
  public ApiResponse<?> cancel(@PathVariable Long id, Authentication a) {
    boolean staff = a
      .getAuthorities()
      .stream()
      .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    return ApiResponse.ok(
      "Order cancelled",
      service.cancel(id, a.getName(), staff)
    );
  }

  @GetMapping
  public ApiResponse<?> list(
    Authentication a,
    @RequestParam(required = false) com.nexora.enums.OrderStatus status,
    org.springframework.data.domain.Pageable page
  ) {
    boolean staff = a
      .getAuthorities()
      .stream()
      .anyMatch(x ->
        java.util.Set.of("ROLE_ADMIN", "ROLE_INVENTORY_MANAGER").contains(
          x.getAuthority()
        )
      );
    return ApiResponse.ok(
      "Orders retrieved",
      com.nexora.dto.response.PageResponse.from(
        service.list(staff ? null : a.getName(), status, page)
      )
    );
  }
}
