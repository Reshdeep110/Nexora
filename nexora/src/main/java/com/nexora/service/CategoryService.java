package com.nexora.service;

import com.nexora.dto.request.CategoryRequest;
import com.nexora.dto.response.ApiResponse;
import com.nexora.entity.Category;
import com.nexora.repository.CategoryRepository;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@org.springframework.stereotype.Service
@org.springframework.transaction.annotation.Transactional
public class CategoryService {

  private final CategoryRepository repo;

  public CategoryService(CategoryRepository r) {
    repo = r;
  }

  public ApiResponse<?> all() {
    return ApiResponse.ok(
      "Categories retrieved",
      repo
        .findAll()
        .stream()
        .map(c ->
          java.util.Map.of(
            "id",
            c.getId(),
            "name",
            c.getName(),
            "description",
            c.getDescription() == null ? "" : c.getDescription()
          )
        )
        .toList()
    );
  }

  public ApiResponse<?> create(CategoryRequest r) {
    if (
      repo.findByNameIgnoreCase(r.name().trim()).isPresent()
    ) throw new com.nexora.exception.BusinessExceptions.Conflict(
      "Category already exists"
    );
    Category c = repo.save(new Category(r.name().trim(), r.description()));
    return ApiResponse.ok(
      "Category created",
      java.util.Map.of("id", c.getId(), "name", c.getName())
    );
  }

  public ApiResponse<?> change(Long id, CategoryRequest r) {
    var c = repo
      .findById(id)
      .orElseThrow(() ->
        new com.nexora.exception.BusinessExceptions.NotFound(
          "Category not found"
        )
      );
    c.edit(r.name().trim(), r.description());
    return ApiResponse.ok(
      "Updated",
      java.util.Map.of("id", id, "name", c.getName())
    );
  }
}
