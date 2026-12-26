package com.nexora.repository;

import com.nexora.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
  Optional<Customer> findByUserId(Long userId);
  Optional<Customer> findByUserEmail(String email);
  Optional<Customer> findByEmailIgnoreCase(String email);
  Page<Customer> findByFullNameContainingIgnoreCaseOrEmailContainingIgnoreCase(
    String name,
    String email,
    Pageable page
  );
}
