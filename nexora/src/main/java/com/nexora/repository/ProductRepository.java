package com.nexora.repository;

import com.nexora.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface ProductRepository extends JpaRepository<Product, Long> {
  Optional<Product> findBySku(String sku);
  Page<Product> findByNameContainingIgnoreCaseAndActiveTrue(
    String name,
    Pageable pageable
  );
  Page<Product> findByCategoryIdAndActiveTrue(
    Long categoryId,
    Pageable pageable
  );

  @EntityGraph(attributePaths = "category")
  @Query(
    "select p from Product p where p.active=?3 and (?2 is null or p.category.id=?2) and (lower(p.name) like lower(concat('%',?1,'%')) or lower(p.sku) like lower(concat('%',?1,'%')))"
  )
  Page<Product> browse(
    String search,
    Long category,
    boolean active,
    Pageable page
  );
}
