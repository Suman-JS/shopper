package com.sumanjs.shopper.modules.auth.repositories;

import com.sumanjs.shopper.modules.auth.entity.RefreshTokenEntity;
import java.time.Instant;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface RefreshTokenRepository extends JpaRepository<RefreshTokenEntity, UUID> {
  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query(
      """
      UPDATE RefreshTokenEntity t
      SET t.revokedAt = :now
      WHERE t.userId = :userId AND t.revokedAt IS NULL
      """)
  int revokeAllForUser(@Param("userId") UUID userId, @Param("now") Instant now);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query(
      """
      UPDATE RefreshTokenEntity t
      SET t.revokedAt = :now
      WHERE t.familyId = :familyId AND t.revokedAt IS NULL
      """)
  int revokeFamily(@Param("familyId") UUID familyId, @Param("now") Instant now);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query(
      """
      UPDATE RefreshTokenEntity t
      SET t.revokedAt = :now
      WHERE t.id = :id AND t.revokedAt IS NULL
      """)
  int revokeIfActive(@Param("id") UUID id, @Param("now") Instant now);
}
