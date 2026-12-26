package com.nexora.service;

import com.nexora.dto.request.OrderRequest;
import com.nexora.dto.response.OrderResponse;
import com.nexora.entity.*;
import com.nexora.enums.OrderStatus;
import com.nexora.exception.BusinessExceptions;
import com.nexora.repository.*;
import java.util.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderService {

  private final OrderRepository orders;
  private final CustomerRepository customers;
  private final InventoryRepository inventory;
  private final StockMovementRepository movements;
  private final UserRepository users;

  public OrderService(
    OrderRepository o,
    CustomerRepository c,
    InventoryRepository i,
    StockMovementRepository m,
    UserRepository u
  ) {
    orders = o;
    customers = c;
    inventory = i;
    movements = m;
    users = u;
  }

  @Transactional
  public OrderResponse create(OrderRequest r, String email) {
    AppUser user = users.findByEmailIgnoreCase(email).orElseThrow();
    Customer customer = customers
      .findByUserId(user.getId())
      .orElseThrow(() ->
        new BusinessExceptions.NotFound("Customer profile not found")
      );
    CustomerOrder order = new CustomerOrder(customer);
    Map<Long, Integer> quantities = new LinkedHashMap<>();
    r.items().forEach(x ->
      quantities.merge(x.productId(), x.quantity(), Integer::sum)
    );
    List<Inventory> locked = new ArrayList<>();
    for (var e : quantities
      .entrySet()
      .stream()
      .sorted(Map.Entry.comparingByKey())
      .toList()) {
      Inventory stock = inventory
        .lockByProductId(e.getKey())
        .orElseThrow(() ->
          new BusinessExceptions.NotFound(
            "Inventory not found for product " + e.getKey()
          )
        );
      if (!stock.getProduct().isActive()) throw new BusinessExceptions.Conflict(
        "Product is inactive"
      );
      if (
        stock.getQuantity() < e.getValue()
      ) throw new BusinessExceptions.InsufficientStock(
        "Insufficient stock for SKU " + stock.getProduct().getSku()
      );
      locked.add(stock);
    }
    for (Inventory stock : locked) {
      int qty = quantities.get(stock.getProduct().getId());
      stock.change(-qty);
      order.addItem(
        new OrderItem(
          stock.getProduct(),
          qty,
          stock.getProduct().getUnitPrice()
        )
      );
      movements.save(
        new StockMovement(stock.getProduct(), -qty, "Order reservation", user)
      );
    }
    if (
      order.getTotalAmount().precision() - order.getTotalAmount().scale() > 10
    ) throw new BusinessExceptions.Conflict("Order exceeds amount limit");
    order.transition(OrderStatus.CONFIRMED);
    return OrderResponse.from(orders.save(order));
  }

  @Transactional
  public OrderResponse changeStatus(
    Long id,
    com.nexora.enums.OrderStatus next
  ) {
    CustomerOrder o = orders
      .lockById(id)
      .orElseThrow(() -> new BusinessExceptions.NotFound("Order not found"));
    if (next == OrderStatus.CANCELLED) throw new IllegalStateException(
      "Use the cancellation endpoint to cancel an order"
    );
    o.transition(next);
    return OrderResponse.from(o);
  }

  @Transactional(readOnly = true)
  public OrderResponse get(Long id, String email, boolean staff) {
    CustomerOrder o = orders
      .findById(id)
      .orElseThrow(() -> new BusinessExceptions.NotFound("Order not found"));
    if (
      !staff &&
      (o.getCustomer().getUser() == null ||
        !o.getCustomer().getUser().getEmail().equalsIgnoreCase(email))
    ) throw new BusinessExceptions.Forbidden("You cannot access this order");
    return OrderResponse.from(o);
  }

  @Transactional
  public OrderResponse cancel(Long id, String email, boolean staff) {
    CustomerOrder o = orders
      .lockById(id)
      .orElseThrow(() -> new BusinessExceptions.NotFound("Order not found"));
    if (
      !staff &&
      (o.getCustomer().getUser() == null ||
        !o.getCustomer().getUser().getEmail().equalsIgnoreCase(email))
    ) throw new BusinessExceptions.Forbidden("You cannot cancel this order");
    o.transition(OrderStatus.CANCELLED);
    var actor = users.findByEmailIgnoreCase(email).orElseThrow();
    for (OrderItem item : o
      .getItems()
      .stream()
      .sorted(Comparator.comparing(i -> i.getProduct().getId()))
      .toList()) {
      Inventory stock = inventory
        .lockByProductId(item.getProduct().getId())
        .orElseThrow();
      stock.change(item.getQuantity());
      movements.save(
        new StockMovement(
          item.getProduct(),
          item.getQuantity(),
          "Order cancellation",
          actor
        )
      );
    }
    return OrderResponse.from(o);
  }

  @Transactional(readOnly = true)
  public org.springframework.data.domain.Page<OrderResponse> list(
    String owner,
    OrderStatus status,
    org.springframework.data.domain.Pageable page
  ) {
    return orders.browse(owner, status, page).map(OrderResponse::from);
  }
}
