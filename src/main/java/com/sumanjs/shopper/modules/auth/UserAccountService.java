package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import com.sumanjs.shopper.modules.auth.repositories.RefreshTokenRepository;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserAccountService {

  private final AuthRepository authRepository;
  private final RefreshTokenRepository refreshTokenRepository;

  @Transactional
  public void markEmailVerified(UUID userId) {
    authRepository
        .findById(userId)
        .ifPresent(user -> {
          if (user.getEmailVerifiedAt() == null) {
            user.setEmailVerifiedAt(Instant.now());
          }
        });
  }

  @Transactional
  public void resetPassword(UUID userId, String newPasswordHash) {
    authRepository
        .findById(userId)
        .ifPresent(user -> {
          user.setPasswordHash(newPasswordHash);
          user.setFailedLoginAttempts(0);
          user.setLockedUntil(null);
        });
    refreshTokenRepository.revokeAllForUser(userId, Instant.now());
  }
}
