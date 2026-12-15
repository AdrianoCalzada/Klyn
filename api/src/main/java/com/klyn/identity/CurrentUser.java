package com.klyn.identity;

import java.util.UUID;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUser {
  private final IdentityService identity;

  public CurrentUser(IdentityService identity) {
    this.identity = identity;
  }

  public UUID id() {
    var auth = SecurityContextHolder.getContext().getAuthentication();
    return UUID.fromString(auth.getName());
  }

  public UUID householdId() {
    return identity.requireHouseholdId(id());
  }
}
