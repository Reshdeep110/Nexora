package com.nexora.service;

import static org.junit.jupiter.api.Assertions.*;

import com.nexora.entity.*;
import com.nexora.enums.OrderStatus;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class OrderDomainTest {

  @Test
  void calculatesOrderTotalFromServerSideLineItems() {
    Category c = new Category("Hardware", null);
    Product p = new Product("SKU-1", "Mouse", null, c, new BigDecimal("12.50"));
    Customer customer = new Customer("Asha", "asha@example.com", null, null);
    CustomerOrder order = new CustomerOrder(customer);
    order.addItem(new OrderItem(p, 2, p.getUnitPrice()));
    assertEquals(new BigDecimal("25.00"), order.getTotalAmount());
  }

  @Test
  void permitsPendingToConfirmedButRejectsIllegalTransition() {
    Customer customer = new Customer("Asha", "asha@example.com", null, null);
    CustomerOrder order = new CustomerOrder(customer);
    order.transition(OrderStatus.CONFIRMED);
    assertEquals(OrderStatus.CONFIRMED, order.getStatus());
    assertThrows(IllegalStateException.class, () ->
      order.transition(OrderStatus.DELIVERED)
    );
  }
}
