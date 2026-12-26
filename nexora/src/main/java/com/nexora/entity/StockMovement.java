package com.nexora.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "stock_movements", indexes = @Index(columnList = "createdAt"))
public class StockMovement extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Product product;

  @Column(nullable = false)
  private int quantityDelta;

  @Column(nullable = false, length = 300)
  private String reason;

  @ManyToOne(fetch = FetchType.LAZY)
  private AppUser performedBy;

  protected StockMovement() {}

  public StockMovement(Product p, int q, String r, AppUser u) {
    product = p;
    quantityDelta = q;
    reason = r;
    performedBy = u;
  }

  public Product getProduct() {
    return product;
  }

  public int getQuantityDelta() {
    return quantityDelta;
  }

  public String getReason() {
    return reason;
  }
}
