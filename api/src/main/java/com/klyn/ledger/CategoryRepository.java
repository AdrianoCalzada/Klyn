package com.klyn.ledger;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface CategoryRepository extends JpaRepository<Category, UUID> {
  @Query("select c from Category c where c.householdId is null or c.householdId = :householdId order by c.name asc")
  List<Category> findAvailable(UUID householdId);

  @Query("select c from Category c where c.id = :id and (c.householdId is null or c.householdId = :householdId)")
  Optional<Category> findAvailableById(UUID id, UUID householdId);
}
