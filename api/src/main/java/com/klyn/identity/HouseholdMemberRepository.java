package com.klyn.identity;

import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HouseholdMemberRepository extends JpaRepository<HouseholdMember, UUID> {
  Optional<HouseholdMember> findFirstByUserIdAndStatus(UUID userId, String status);
}
