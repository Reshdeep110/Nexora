package com.nexora.dto.response;

import com.nexora.entity.Customer;
import java.time.Instant;

public record CustomerResponse(
  Long id,
  String fullName,
  String email,
  String phone,
  Instant createdAt
) {
  public static CustomerResponse from(Customer c) {
    return new CustomerResponse(
      c.getId(),
      c.getFullName(),
      c.getEmail(),
      c.getPhone(),
      c.getCreatedAt()
    );
  }
}
