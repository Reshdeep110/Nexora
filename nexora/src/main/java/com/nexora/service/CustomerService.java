package com.nexora.service;

import com.nexora.dto.request.CustomerRequest;
import com.nexora.dto.response.*;
import com.nexora.exception.BusinessExceptions;
import com.nexora.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CustomerService {

  private final CustomerRepository customers;
  private final OrderRepository orders;

  public CustomerService(CustomerRepository c, OrderRepository o) {
    customers = c;
    orders = o;
  }

  @Transactional(readOnly = true)
  public CustomerResponse get(Long id) {
    return CustomerResponse.from(
      customers
        .findById(id)
        .orElseThrow(() ->
          new BusinessExceptions.NotFound("Customer not found")
        )
    );
  }

  @Transactional
  public CustomerResponse update(Long id, CustomerRequest r) {
    var c = customers
      .findById(id)
      .orElseThrow(() -> new BusinessExceptions.NotFound("Customer not found"));
    c.update(r.fullName(), r.phone());
    if (c.getUser() != null) c.getUser().update(
      r.fullName(),
      c.getUser().isActive()
    );
    return CustomerResponse.from(c);
  }

  @Transactional(readOnly = true)
  public Page<OrderResponse> history(
    Long id,
    String email,
    boolean staff,
    Pageable page
  ) {
    var c = customers
      .findById(id)
      .orElseThrow(() -> new BusinessExceptions.NotFound("Customer not found"));
    if (
      !staff &&
      (c.getUser() == null || !c.getUser().getEmail().equalsIgnoreCase(email))
    ) throw new BusinessExceptions.Forbidden(
      "You cannot access this customer's orders"
    );
    return orders.findByCustomerId(id, page).map(OrderResponse::from);
  }

  @Transactional(readOnly = true)
  public Page<CustomerResponse> list(String term, Pageable page) {
    return customers
      .findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
        term,
        term,
        page
      )
      .map(CustomerResponse::from);
  }

  @Transactional(readOnly = true)
  public CustomerResponse mine(String email) {
    return CustomerResponse.from(
      customers
        .findByUserEmail(email)
        .orElseThrow(() ->
          new BusinessExceptions.NotFound("Customer not found")
        )
    );
  }

  @Transactional
  public CustomerResponse create(com.nexora.dto.request.NewCustomer r) {
    return CustomerResponse.from(
      customers.save(
        new com.nexora.entity.Customer(r.fullName(), r.email(), r.phone(), null)
      )
    );
  }

  @Transactional
  public CustomerResponse editMine(String email, CustomerRequest r) {
    return update(mine(email).id(), r);
  }
}
