package com.klyn.ledger;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "categories")
public class Category {
  @Id
  private UUID id;
  @Column(name = "household_id")
  private UUID householdId;
  @Column(nullable = false)
  private String name;
  @Column(nullable = false)
  private String kind;
  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected Category() {}

  public UUID getId() { return id; }
  public UUID getHouseholdId() { return householdId; }
  public String getName() { return name; }
  public String getKind() { return kind; }
}
