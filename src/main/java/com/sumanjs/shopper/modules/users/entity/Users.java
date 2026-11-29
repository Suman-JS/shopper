package com.sumanjs.shopper.modules.users.entity;

import com.sumanjs.shopper.common.enums.RolesEnum;
import com.sumanjs.shopper.common.enums.StatusEnum;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class Users {

  @Id
  @GeneratedValue(strategy = GenerationType.UUID)
  @Column(nullable = false, updatable = false)
  private UUID id;

  @Column(name = "first_name", nullable = false, length = 255)
  private String firstName;

  @Column(name = "last_name", nullable = false, length = 255)
  private String lastName;

  @Column(name = "email_address", nullable = false, length = 255)
  private String emailAddress;

  @Column(name = "email_verified_at", nullable = true)
  private Instant emailVerifiedAt;

  @Column(name = "country_code", length = 10)
  private String countryCode;

  @Column(name = "phone_number", length = 20)
  private String phoneNumber;

  @Column(name = "phone_e164")
  private String phone;

  @Column(name = "phone_verified_at", nullable = true)
  private Instant phoneVerifiedAt;

  @Column(nullable = false, length = 255, name = "password_hash")
  private String passwordHash;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(nullable = false, columnDefinition = "public.user_status")
  private StatusEnum status = StatusEnum.ACTIVE;

  @Enumerated(EnumType.STRING)
  @JdbcTypeCode(SqlTypes.NAMED_ENUM)
  @Column(nullable = false, columnDefinition = "public.user_roles")
  private RolesEnum role = RolesEnum.USER;

  @Column(name = "failed_login_attempts", nullable = false)
  private int failedLoginAttempts = 0;

  @Column(name = "locked_until")
  private Instant lockedUntil;

  @CreationTimestamp
  @Column(name = "created_at", nullable = false, updatable = false)
  private Instant createdAt;

  @UpdateTimestamp
  @Column(name = "updated_at", nullable = false)
  private Instant updatedAt;

  @Column(name = "deleted_at")
  private Instant deletedAt;

  @PrePersist
  @PreUpdate
  private void normalizeEmailAddress() {
    if (emailAddress != null) {
      emailAddress = emailAddress.trim().toLowerCase(Locale.ROOT);
    }
  }
}
