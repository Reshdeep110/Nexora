package com.nexora.controller;

import com.nexora.dto.request.ProductRequest;
import com.nexora.dto.response.*;
import com.nexora.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

  private final ProductService service;

  public ProductController(ProductService s) {
    service = s;
  }

  @GetMapping
  public ApiResponse<?> list(
    org.springframework.security.core.Authentication auth,
    @RequestParam(defaultValue = "true") boolean active,
    @RequestParam(required = false) String search,
    @RequestParam(required = false) Long categoryId,
    @PageableDefault(size = 20, sort = "name") Pageable page
  ) {
    if (
      !active &&
      (auth == null ||
        auth
          .getAuthorities()
          .stream()
          .noneMatch(x ->
            java.util.Set.of("ROLE_ADMIN", "ROLE_INVENTORY_MANAGER").contains(
              x.getAuthority()
            )
          ))
    ) throw new com.nexora.exception.BusinessExceptions.Forbidden("Staff only");
    return ApiResponse.ok(
      "Products retrieved",
      com.nexora.dto.response.PageResponse.from(
        service.list(search, categoryId, active, page)
      )
    );
  }

  @GetMapping("/{id}")
  @org.springframework.security.access.prepost.PostAuthorize(
    "returnObject.data().active() or hasAnyRole('ADMIN','INVENTORY_MANAGER')"
  )
  public ApiResponse<?> get(@PathVariable Long id) {
    return ApiResponse.ok("Product retrieved", service.get(id));
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ResponseEntity<?> create(@Valid @RequestBody ProductRequest r) {
    return ResponseEntity.status(201).body(
      ApiResponse.ok("Product created", service.create(r))
    );
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> update(
    @PathVariable Long id,
    @Valid @RequestBody ProductRequest r
  ) {
    return ApiResponse.ok("Product updated", service.update(id, r));
  }

  @PatchMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> patch(
    @PathVariable Long id,
    @Valid @RequestBody com.nexora.dto.request.ProductPatch r
  ) {
    return ApiResponse.ok("Product updated", service.patch(id, r));
  }

  @DeleteMapping("/{id}")
  @PreAuthorize("hasRole('ADMIN')")
  public ResponseEntity<Void> delete(@PathVariable Long id) {
    service.deactivate(id);
    return ResponseEntity.noContent().build();
  }
}
