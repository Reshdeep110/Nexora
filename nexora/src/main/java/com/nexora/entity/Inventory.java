package com.nexora.entity;

import jakarta.persistence.*;

@Entity
@Table(name = "inventory")
public class Inventory extends BaseEntity {

  @OneToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "product_id", nullable = false, unique = true)
  private Product product;

  @Column(nullable = false)
  private int quantity;

  @Version
  private long version;

  protected Inventory() {}

  public Inventory(Product p, int q) {
    product = p;
    quantity = q;
  }

  public Product getProduct() {
    return product;
  }

  public int getQuantity() {
    return quantity;
  }

  public void change(int delta) {
    if (quantity + delta < 0) throw new IllegalArgumentException(
      "Stock cannot become negative"
    );
    quantity += delta;
  }
}
