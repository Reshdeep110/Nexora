package com.nexora.dto.response;

public record TokenResponse(
  String accessToken,
  String tokenType,
  String email,
  String role
) {}
