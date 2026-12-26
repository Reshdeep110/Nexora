package com.nexora.repository;

import com.nexora.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;

public interface OrderRepository extends JpaRepository<CustomerOrder, Long> {
  Page<CustomerOrder> findByCustomerId(Long customerId, Pageable pageable);
  List<CustomerOrder> findByCustomerIdOrderByCreatedAtDesc(Long customerId);

  @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("select o from CustomerOrder o where o.id=?1")
  Optional<CustomerOrder> lockById(Long id);

  @Query(
    "select o from CustomerOrder o where (?1 is null or o.customer.user.email=?1) and (?2 is null or o.status=?2) order by o.id desc"
  )
  Page<CustomerOrder> browse(
    String email,
    com.nexora.enums.OrderStatus status,
    Pageable page
  );
}
