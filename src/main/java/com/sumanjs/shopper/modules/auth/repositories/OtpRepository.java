package com.sumanjs.shopper.modules.auth.repositories;

import com.sumanjs.shopper.modules.auth.entity.OtpEntity;
import com.sumanjs.shopper.modules.auth.enums.OtpPurposeEnum;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OtpRepository extends JpaRepository<OtpEntity, UUID> {

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query(
      """
      UPDATE OtpEntity o
      SET o.consumedAt = :now
      WHERE o.id = :id AND o.consumedAt IS NULL
      """)
  int consume(@Param("id") UUID id, @Param("now") Instant now);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query("DELETE FROM OtpEntity o WHERE o.userId = :userId AND o.purpose = :purpose")
  void deleteAllFor(@Param("userId") UUID userId, @Param("purpose") OtpPurposeEnum purpose);

  Optional<OtpEntity> findFirstByUserIdAndPurposeOrderByCreatedAtDesc(
      UUID userId, OtpPurposeEnum purpose);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query(
      """
      UPDATE OtpEntity o
      SET o.attempts = o.attempts + 1
      WHERE o.id = :id AND o.attempts < :max AND o.consumedAt IS NULL
      """)
  int registerAttempt(@Param("id") UUID id, @Param("max") int max);
}
