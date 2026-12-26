package com.nexora.repository;

import com.nexora.entity.*;
import java.util.*;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface StockMovementRepository
  extends JpaRepository<StockMovement, Long>
{
  List<StockMovement> findTop100ByProductIdOrderByCreatedAtDesc(Long productId);
}
