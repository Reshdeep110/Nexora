package com.nexora.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
public class HealthController {

  private final JdbcTemplate db;

  public HealthController(JdbcTemplate db) {
    this.db = db;
  }

  @GetMapping("/api/v1/health")
  public java.util.Map<String, String> health() {
    db.queryForObject("select 1", Integer.class);
    return java.util.Map.of("status", "UP");
  }
}
