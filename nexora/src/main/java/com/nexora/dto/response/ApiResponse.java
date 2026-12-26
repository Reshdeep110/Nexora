package com.nexora.dto.response;

import java.time.Instant;

public record ApiResponse<T>(
  boolean success,
  String message,
  T data,
  Instant timestamp
) {
  public static <T> ApiResponse<T> ok(String m, T d) {
    return new ApiResponse<>(true, m, d, Instant.now());
  }

  public static ApiResponse<Void> error(String m) {
    return new ApiResponse<>(false, m, null, Instant.now());
  }
}
