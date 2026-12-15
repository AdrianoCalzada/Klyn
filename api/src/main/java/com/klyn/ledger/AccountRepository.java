package com.klyn.ledger;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, UUID> {
  List<Account> findByHouseholdIdOrderByCreatedAtAsc(UUID householdId);
  Optional<Account> findByIdAndHouseholdId(UUID id, UUID householdId);
}
