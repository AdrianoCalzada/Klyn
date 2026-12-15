package com.klyn.identity;

import java.time.Instant;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class IdentityService {
  private static final String DEFAULT_EMAIL = "dev@klyn.local";
  private static final String DEFAULT_NAME = "Pessoa Klyn";
  private static final String DEFAULT_TIMEZONE = "America/Sao_Paulo";

  private final UserRepository users;
  private final HouseholdRepository households;
  private final HouseholdMemberRepository members;

  public IdentityService(UserRepository users, HouseholdRepository households, HouseholdMemberRepository members) {
    this.users = users;
    this.households = households;
    this.members = members;
  }

  @Transactional
  public User ensureDevUser(String email, String displayName) {
    String resolvedEmail = (email == null || email.isBlank()) ? DEFAULT_EMAIL : email.trim().toLowerCase();
    String resolvedName = (displayName == null || displayName.isBlank()) ? DEFAULT_NAME : displayName.trim();
    return users.findByEmail(resolvedEmail).orElseGet(() -> createUser(resolvedEmail, resolvedName));
  }

  @Transactional
  public User ensureDevUser() {
    return ensureDevUser(DEFAULT_EMAIL, DEFAULT_NAME);
  }

  private User createUser(String email, String displayName) {
    Instant now = Instant.now();
    User user = users.save(new User(UUID.randomUUID(), email, displayName, DEFAULT_TIMEZONE, now));
    Household household = households.save(new Household(UUID.randomUUID(), "Espaço pessoal", "PERSONAL", now));
    members.save(new HouseholdMember(UUID.randomUUID(), household.getId(), user.getId(), "OWNER", "ACTIVE", now));
    return user;
  }

  @Transactional(readOnly = true)
  public User requireUser(UUID userId) {
    return users.findById(userId).orElseThrow(() -> new IllegalArgumentException("user not found"));
  }

  @Transactional(readOnly = true)
  public UUID requireHouseholdId(UUID userId) {
    return members.findFirstByUserIdAndStatus(userId, "ACTIVE")
        .map(HouseholdMember::getHouseholdId)
        .orElseThrow(() -> new IllegalArgumentException("household not found"));
  }

  public record SessionUser(UUID id, String email, String displayName, UUID householdId) {}

  @Transactional(readOnly = true)
  public SessionUser sessionFor(UUID userId) {
    User user = requireUser(userId);
    UUID householdId = requireHouseholdId(userId);
    return new SessionUser(user.getId(), user.getEmail(), user.getDisplayName(), householdId);
  }
}
