package com.nexora.repository;

import com.nexora.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
  Optional<Inventory> findByProductId(Long productId);

  @Lock(jakarta.persistence.LockModeType.PESSIMISTIC_WRITE)
  @Query("select i from Inventory i where i.product.id=:productId")
  Optional<Inventory> lockByProductId(@Param("productId") Long productId);

  @EntityGraph(attributePaths = "product")
  @Query(
    "select i from Inventory i where lower(i.product.name) like lower(concat('%',?1,'%')) or lower(i.product.sku) like lower(concat('%',?1,'%')) order by i.product.name,i.id"
  )
  Page<Inventory> browse(String search, Pageable page);
}
