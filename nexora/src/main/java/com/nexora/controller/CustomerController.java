package com.nexora.controller;

import com.nexora.dto.request.CustomerRequest;
import com.nexora.dto.response.ApiResponse;
import com.nexora.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/customers")
public class CustomerController {

  private final CustomerService service;

  public CustomerController(CustomerService s) {
    service = s;
  }

  @GetMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> get(@PathVariable Long id) {
    return ApiResponse.ok("Customer retrieved", service.get(id));
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> update(
    @PathVariable Long id,
    @Valid @RequestBody CustomerRequest r
  ) {
    return ApiResponse.ok("Customer updated", service.update(id, r));
  }

  @GetMapping("/{id}/orders")
  public ApiResponse<?> history(
    @PathVariable Long id,
    Authentication a,
    @PageableDefault(
      size = 20,
      sort = "createdAt",
      direction = Sort.Direction.DESC
    ) Pageable page
  ) {
    boolean staff = a
      .getAuthorities()
      .stream()
      .anyMatch(
        x ->
          x.getAuthority().equals("ROLE_ADMIN") ||
          x.getAuthority().equals("ROLE_INVENTORY_MANAGER")
      );
    return ApiResponse.ok(
      "Customer order history",
      com.nexora.dto.response.PageResponse.from(
        service.history(id, a.getName(), staff, page)
      )
    );
  }

  @GetMapping
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> list(
    @RequestParam(defaultValue = "") String search,
    @PageableDefault(size = 20, sort = "id") Pageable page
  ) {
    return ApiResponse.ok(
      "Customers",
      com.nexora.dto.response.PageResponse.from(service.list(search, page))
    );
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
  public ApiResponse<?> create(
    @Valid @RequestBody com.nexora.dto.request.NewCustomer body
  ) {
    return ApiResponse.ok("Customer created", service.create(body));
  }

  @GetMapping("/me")
  @PreAuthorize("hasRole('CUSTOMER')")
  public ApiResponse<?> mine(Authentication a) {
    return ApiResponse.ok("Profile", service.mine(a.getName()));
  }

  @PutMapping("/me")
  @PreAuthorize("hasRole('CUSTOMER')")
  public ApiResponse<?> editMine(
    Authentication a,
    @Valid @RequestBody CustomerRequest r
  ) {
    return ApiResponse.ok("Profile updated", service.editMine(a.getName(), r));
  }
}
