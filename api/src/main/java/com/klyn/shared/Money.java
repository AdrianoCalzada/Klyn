package com.klyn.shared;

import java.math.BigDecimal;
import java.math.RoundingMode;

public final class Money {
  public static final int SCALE = 4;
  public static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
  private static final BigDecimal MAX_MAGNITUDE = new BigDecimal("1000000000000000");

  private Money() {}

  public static BigDecimal parse(String raw) {
    if (raw == null || raw.isBlank()) {
      throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "amount is required");
    }
    String trimmed = raw.trim();
    if (!trimmed.matches("[+-]?\\d{1,30}(\\.\\d{1,12})?")) {
      throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "amount must be a decimal number");
    }
    BigDecimal value;
    try {
      value = new BigDecimal(trimmed);
    } catch (NumberFormatException e) {
      throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "amount must be a decimal number");
    }
    return normalize(value);
  }

  public static BigDecimal normalize(BigDecimal value) {
    if (value == null) throw new IllegalArgumentException("amount is required");
    if (value.abs().compareTo(MAX_MAGNITUDE) >= 0) {
      throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "amount is too large");
    }
    return value.setScale(SCALE, ROUNDING);
  }

  public static BigDecimal requirePositive(BigDecimal value) {
    BigDecimal normalized = normalize(value);
    if (normalized.compareTo(BigDecimal.ZERO) <= 0) {
      throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "amount must be positive");
    }
    return normalized;
  }

  public static BigDecimal requireNonNegative(BigDecimal value) {
    BigDecimal normalized = normalize(value);
    if (normalized.compareTo(BigDecimal.ZERO) < 0) {
      throw new ApiException(org.springframework.http.HttpStatus.BAD_REQUEST, "INVALID_AMOUNT", "amount cannot be negative");
    }
    return normalized;
  }

  public static String toStringValue(BigDecimal value) {
    return normalize(value).toPlainString();
  }
}
