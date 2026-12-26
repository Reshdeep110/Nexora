package com.nexora.service;

import com.nexora.dto.request.ProductRequest;
import com.nexora.dto.response.ProductResponse;
import com.nexora.entity.*;
import com.nexora.exception.BusinessExceptions;
import com.nexora.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@org.springframework.validation.annotation.Validated
public class ProductService {

  private final ProductRepository products;
  private final CategoryRepository categories;
  private final InventoryRepository inventory;

  public ProductService(
    ProductRepository p,
    CategoryRepository c,
    InventoryRepository i
  ) {
    products = p;
    categories = c;
    inventory = i;
  }

  @Transactional
  public ProductResponse create(ProductRequest r) {
    if (
      products.findBySku(r.sku()).isPresent()
    ) throw new BusinessExceptions.Conflict("SKU already exists");
    Category c = categories
      .findById(r.categoryId())
      .orElseThrow(() -> new BusinessExceptions.NotFound("Category not found"));
    Product p = products.save(
      new Product(r.sku(), r.name(), r.description(), c, r.unitPrice())
    );
    inventory.save(new Inventory(p, 0));
    return ProductResponse.from(p);
  }

  @Transactional(readOnly = true)
  public Page<ProductResponse> list(
    String q,
    Long category,
    boolean active,
    Pageable pageable
  ) {
    if (
      pageable
        .getSort()
        .stream()
        .anyMatch(
          o ->
            !java.util.Set.of(
              "id",
              "sku",
              "name",
              "unitPrice",
              "createdAt",
              "updatedAt",
              "active"
            ).contains(o.getProperty())
        )
    ) throw new IllegalArgumentException();
    Page<Product> page = products.browse(
      q == null ? "" : q,
      category,
      active,
      pageable
    );
    return page.map(ProductResponse::from);
  }

  @Transactional(readOnly = true)
  public ProductResponse get(Long id) {
    return ProductResponse.from(
      products
        .findById(id)
        .orElseThrow(() -> new BusinessExceptions.NotFound("Product not found"))
    );
  }

  @Transactional
  public ProductResponse update(
    Long id,
    @jakarta.validation.Valid ProductRequest r
  ) {
    Product p = products
      .findById(id)
      .orElseThrow(() -> new BusinessExceptions.NotFound("Product not found"));
    products
      .findBySku(r.sku())
      .filter(x -> !x.getId().equals(id))
      .ifPresent(x -> {
        throw new BusinessExceptions.Conflict("SKU already exists");
      });
    Category c = categories
      .findById(r.categoryId())
      .orElseThrow(() -> new BusinessExceptions.NotFound("Category not found"));
    p.changeSku(r.sku());
    p.update(r.name(), r.description(), c, r.unitPrice(), p.isActive());
    return ProductResponse.from(p);
  }

  @Transactional
  public void deactivate(Long id) {
    Product p = products
      .findById(id)
      .orElseThrow(() -> new BusinessExceptions.NotFound("Product not found"));
    p.deactivate();
  }

  @Transactional
  public ProductResponse patch(Long id, com.nexora.dto.request.ProductPatch r) {
    var p = get(id);
    var merged = new ProductRequest(
      r.sku() == null ? p.sku() : r.sku(),
      r.name() == null ? p.name() : r.name(),
      r.description() == null ? p.description() : r.description(),
      r.categoryId() == null ? p.categoryId() : r.categoryId(),
      r.unitPrice() == null ? p.unitPrice() : r.unitPrice()
    );
    if (
      merged.name().isBlank() || merged.sku().isBlank()
    ) throw new IllegalArgumentException();
    return update(id, merged);
  }
}
