package com.klyn.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "household_members")
public class HouseholdMember {
  @Id
  private UUID id;
  @Column(name = "household_id", nullable = false)
  private UUID householdId;
  @Column(name = "user_id", nullable = false)
  private UUID userId;
  @Column(nullable = false)
  private String role;
  @Column(nullable = false)
  private String status;
  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected HouseholdMember() {}

  public HouseholdMember(UUID id, UUID householdId, UUID userId, String role, String status, Instant createdAt) {
    this.id = id;
    this.householdId = householdId;
    this.userId = userId;
    this.role = role;
    this.status = status;
    this.createdAt = createdAt;
  }

  public UUID getId() { return id; }
  public UUID getHouseholdId() { return householdId; }
  public UUID getUserId() { return userId; }
  public String getRole() { return role; }
}
