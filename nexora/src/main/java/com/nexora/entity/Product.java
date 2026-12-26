package com.nexora.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(
  name = "products",
  uniqueConstraints = @UniqueConstraint(columnNames = "sku"),
  indexes = @Index(columnList = "name")
)
public class Product extends BaseEntity {

  @Column(nullable = false, unique = true)
  private String sku;

  @Column(nullable = false)
  private String name;

  @Column(length = 2000)
  private String description;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "category_id")
  private Category category;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal unitPrice;

  @Column(nullable = false)
  private boolean active = true;

  protected Product() {}

  public Product(String sku, String n, String d, Category c, BigDecimal price) {
    this.sku = sku;
    name = n;
    description = d;
    category = c;
    unitPrice = price;
  }

  public String getSku() {
    return sku;
  }

  public String getName() {
    return name;
  }

  public String getDescription() {
    return description;
  }

  public Category getCategory() {
    return category;
  }

  public BigDecimal getUnitPrice() {
    return unitPrice;
  }

  public boolean isActive() {
    return active;
  }

  public void update(String n, String d, Category c, BigDecimal p, boolean a) {
    name = n;
    description = d;
    category = c;
    unitPrice = p;
    active = a;
  }

  public void deactivate() {
    active = false;
  }

  public void changeSku(String value) {
    sku = value;
  }
}
