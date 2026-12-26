package com.nexora.controller;

import com.nexora.dto.request.CategoryRequest;
import com.nexora.dto.response.ApiResponse;
import com.nexora.entity.Category;
import com.nexora.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

  private final com.nexora.service.CategoryService service;

  public CategoryController(com.nexora.service.CategoryService s) {
    service = s;
  }

  @GetMapping
  public ApiResponse<?> all() {
    return service.all();
  }

  @PostMapping
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> create(@Valid @RequestBody CategoryRequest r) {
    return service.create(r);
  }

  @PutMapping("/{id}")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> change(
    @PathVariable Long id,
    @Valid @RequestBody CategoryRequest r
  ) {
    return service.change(id, r);
  }
}
