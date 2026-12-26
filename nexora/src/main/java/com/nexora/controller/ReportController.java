package com.nexora.controller;

import com.nexora.dto.response.ApiResponse;
import com.nexora.service.Reports;
import java.time.LocalDate;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@io.swagger.v3.oas.annotations.security.SecurityRequirement(name = "bearerAuth")
@RestController
@RequestMapping("/api/v1/reports")
public class ReportController {

  private final Reports reports;

  public ReportController(Reports r) {
    reports = r;
  }

  @GetMapping("/summary")
  @PreAuthorize("hasRole('ADMIN')")
  public ApiResponse<?> summary() {
    return ApiResponse.ok("Operational summary", reports.summary());
  }

  @GetMapping("/inventory")
  @PreAuthorize("hasAnyRole('ADMIN','INVENTORY_MANAGER')")
  public ApiResponse<?> stock() {
    return ApiResponse.ok("Stock summary", reports.inventory());
  }

  @GetMapping("/orders")
  @PreAuthorize("hasAnyRole('ADMIN','CUSTOMER')")
  public ApiResponse<?> orders(
    Authentication a,
    @RequestParam(defaultValue = "0001-01-01") LocalDate from,
    @RequestParam(defaultValue = "9999-01-01") LocalDate to
  ) {
    boolean admin = a
      .getAuthorities()
      .stream()
      .anyMatch(x -> x.getAuthority().equals("ROLE_ADMIN"));
    return ApiResponse.ok(
      "Order summary",
      reports.orders(admin ? null : a.getName(), from, to)
    );
  }
}
