package com.klyn.shared;

import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;

public final class SaoPaulo {
  public static final ZoneId ZONE = ZoneId.of("America/Sao_Paulo");
  public static final String ZONE_NAME = "America/Sao_Paulo";

  private SaoPaulo() {}

  public static LocalDate today() {
    return LocalDate.now(ZONE);
  }

  public static LocalDate localDateOf(Instant instant) {
    return instant.atZone(ZONE).toLocalDate();
  }

  public static YearMonth currentMonth() {
    return YearMonth.from(today());
  }
}
