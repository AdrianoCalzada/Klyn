package com.klyn.ledger;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "accounts")
public class Account {
  @Id
  private UUID id;
  @Column(name = "household_id", nullable = false)
  private UUID householdId;
  @Column(nullable = false)
  private String name;
  @Column(nullable = false)
  private String type;
  @Column(nullable = false, length = 3)
  private String currency;
  @Column(name = "opening_balance", nullable = false, precision = 19, scale = 4)
  private BigDecimal openingBalance;
  @Column(name = "created_at", nullable = false)
  private Instant createdAt;
  @Column(name = "archived_at")
  private Instant archivedAt;

  protected Account() {}

  public Account(UUID id, UUID householdId, String name, String type, String currency, BigDecimal openingBalance, Instant createdAt) {
    this.id = id;
    this.householdId = householdId;
    this.name = name;
    this.type = type;
    this.currency = currency;
    this.openingBalance = openingBalance;
    this.createdAt = createdAt;
  }

  public UUID getId() { return id; }
  public UUID getHouseholdId() { return householdId; }
  public String getName() { return name; }
  public String getType() { return type; }
  public String getCurrency() { return currency; }
  public BigDecimal getOpeningBalance() { return openingBalance; }
  public Instant getCreatedAt() { return createdAt; }
}
