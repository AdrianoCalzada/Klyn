package com.klyn.identity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "households")
public class Household {
  @Id
  private UUID id;
  @Column(nullable = false)
  private String name;
  @Column(nullable = false)
  private String kind;
  @Column(name = "created_at", nullable = false)
  private Instant createdAt;

  protected Household() {}

  public Household(UUID id, String name, String kind, Instant createdAt) {
    this.id = id;
    this.name = name;
    this.kind = kind;
    this.createdAt = createdAt;
  }

  public UUID getId() { return id; }
  public String getName() { return name; }
  public String getKind() { return kind; }
}
