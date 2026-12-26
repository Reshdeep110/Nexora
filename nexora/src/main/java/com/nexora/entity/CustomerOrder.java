package com.nexora.entity;

import com.nexora.enums.OrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.*;

@Entity
@Table(name = "customer_orders", indexes = @Index(columnList = "createdAt"))
public class CustomerOrder extends BaseEntity {

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Customer customer;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private OrderStatus status = OrderStatus.PENDING;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal totalAmount = BigDecimal.ZERO;

  @OneToMany(
    mappedBy = "order",
    cascade = CascadeType.ALL,
    orphanRemoval = true
  )
  private List<OrderItem> items = new ArrayList<>();

  protected CustomerOrder() {}

  public CustomerOrder(Customer c) {
    customer = c;
  }

  public void addItem(OrderItem i) {
    items.add(i);
    i.setOrder(this);
    totalAmount = totalAmount.add(i.getLineTotal());
  }

  public Customer getCustomer() {
    return customer;
  }

  public OrderStatus getStatus() {
    return status;
  }

  public BigDecimal getTotalAmount() {
    return totalAmount;
  }

  public List<OrderItem> getItems() {
    return Collections.unmodifiableList(items);
  }

  public void transition(OrderStatus next) {
    boolean ok = switch (status) {
      case PENDING -> next == OrderStatus.CONFIRMED ||
        next == OrderStatus.CANCELLED;
      case CONFIRMED -> next == OrderStatus.PROCESSING ||
        next == OrderStatus.CANCELLED;
      case PROCESSING -> next == OrderStatus.SHIPPED;
      case SHIPPED -> next == OrderStatus.DELIVERED;
      default -> false;
    };
    if (!ok) throw new IllegalStateException(
      "Invalid order transition: " + status + " -> " + next
    );
    status = next;
  }
}
