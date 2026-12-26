package com.nexora.service;

import static org.junit.jupiter.api.Assertions.*;

import com.nexora.entity.Category;
import com.nexora.entity.Inventory;
import com.nexora.entity.Product;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class InventoryDomainTest {

  @Test
  void appliesStockDeltasWithoutAllowingNegativeQuantity() {
    Product product = new Product(
      "NX-01",
      "Keyboard",
      null,
      new Category("Peripherals", null),
      new BigDecimal("25.00")
    );
    Inventory inventory = new Inventory(product, 8);
    inventory.change(-3);
    assertEquals(5, inventory.getQuantity());
    assertThrows(IllegalArgumentException.class, () -> inventory.change(-6));
    assertEquals(5, inventory.getQuantity());
  }
}
