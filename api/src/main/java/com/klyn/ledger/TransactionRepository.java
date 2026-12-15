package com.klyn.ledger;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
  @Query("select t from Transaction t where t.householdId = :householdId and t.occurredOn >= :from and t.occurredOn <= :to order by t.occurredOn desc, t.createdAt desc")
  List<Transaction> findMonth(UUID householdId, LocalDate from, LocalDate to);

  List<Transaction> findByHouseholdIdOrderByOccurredOnDescCreatedAtDesc(UUID householdId);
}
