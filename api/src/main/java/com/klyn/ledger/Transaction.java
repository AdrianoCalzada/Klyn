package com.klyn.ledger;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "transactions")
public class Transaction {
  @Id
  private UUID id;
  @Column(name = "household_id", nullable = false)
  private UUID householdId;
  @Column(name = "account_id")
  private UUID accountId;
  @Column(name = "category_id")
  private UUID categoryId;
  @Column(nullable = false)
  private String type;
  @Column(nullable = false, precision = 19, scale = 4)
  private BigDecimal amount;
  @Column(nullable = false, length = 3)
  private String currency;
  @Column(name = "occurred_on", nullable = false)
  private LocalDate occurredOn;
  @Column(nullable = false)
  private String description;
  private String merchant;
  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected Transaction() {}

  public Transaction(UUID id, UUID householdId, UUID accountId, UUID categoryId, String type,
      BigDecimal amount, String currency, LocalDate occurredOn, String description, String merchant, Instant createdAt) {
    this.id = id;
    this.householdId = householdId;
    this.accountId = accountId;
    this.categoryId = categoryId;
    this.type = type;
    this.amount = amount;
    this.currency = currency;
    this.occurredOn = occurredOn;
    this.description = description;
    this.merchant = merchant;
    this.createdAt = createdAt;
  }

  public UUID getId() { return id; }
  public UUID getHouseholdId() { return householdId; }
  public UUID getAccountId() { return accountId; }
  public UUID getCategoryId() { return categoryId; }
  public String getType() { return type; }
  public BigDecimal getAmount() { return amount; }
  public String getCurrency() { return currency; }
  public LocalDate getOccurredOn() { return occurredOn; }
  public String getDescription() { return description; }
  public String getMerchant() { return merchant; }
  public Instant getCreatedAt() { return createdAt; }
}
