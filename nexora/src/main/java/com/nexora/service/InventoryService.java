package com.nexora.service;

import com.nexora.dto.request.InventoryAdjustmentRequest;
import com.nexora.dto.response.InventoryResponse;
import com.nexora.entity.*;
import com.nexora.exception.BusinessExceptions;
import com.nexora.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

  private final InventoryRepository inventory;
  private final ProductRepository products;
  private final StockMovementRepository movements;
  private final UserRepository users;

  public InventoryService(
    InventoryRepository i,
    ProductRepository p,
    StockMovementRepository m,
    UserRepository u
  ) {
    inventory = i;
    products = p;
    movements = m;
    users = u;
  }

  @Transactional(readOnly = true)
  public InventoryResponse get(Long productId) {
    return InventoryResponse.from(
      inventory
        .findByProductId(productId)
        .orElseThrow(() ->
          new BusinessExceptions.NotFound("Inventory not found")
        )
    );
  }

  @Transactional
  public InventoryResponse adjust(InventoryAdjustmentRequest r, String email) {
    if (r.quantityDelta() == 0) throw new IllegalArgumentException(
      "Quantity delta must not be zero"
    );
    Inventory i = inventory
      .lockByProductId(r.productId())
      .orElseThrow(() ->
        new BusinessExceptions.NotFound("Inventory not found")
      );
    if (
      (long) i.getQuantity() + r.quantityDelta() > Integer.MAX_VALUE
    ) throw new BusinessExceptions.Conflict("Stock exceeds storage limit");
    if (
      i.getQuantity() + r.quantityDelta() < 0
    ) throw new BusinessExceptions.InsufficientStock(
      "Adjustment would make stock negative"
    );
    i.change(r.quantityDelta());
    AppUser actor = users.findByEmailIgnoreCase(email).orElse(null);
    movements.save(
      new StockMovement(i.getProduct(), r.quantityDelta(), r.reason(), actor)
    );
    return InventoryResponse.from(i);
  }

  @Transactional(readOnly = true)
  public org.springframework.data.domain.Page<InventoryResponse> list(
    String term,
    org.springframework.data.domain.Pageable page
  ) {
    return inventory.browse(term, page).map(InventoryResponse::from);
  }
}
