package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import java.time.Duration;
import java.time.Instant;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class LoginAttemptService {

  static final int MAX_FAILED_ATTEMPTS = 5;
  static final Duration LOCK_DURATION = Duration.ofMinutes(15);

  private final AuthRepository authRepository;

  @Transactional
  public void recordFailure(String emailAddress) {
    authRepository
        .findByEmailAddress(emailAddress)
        .ifPresent(user -> {
          int attempts = user.getFailedLoginAttempts() + 1;
          if (attempts >= MAX_FAILED_ATTEMPTS) {
            user.setLockedUntil(Instant.now().plus(LOCK_DURATION));
            attempts = 0;
          }
          user.setFailedLoginAttempts(attempts);
        });
  }

  @Transactional
  public void recordSuccess(UUID userId) {
    authRepository
        .findById(userId)
        .ifPresent(user -> {
          if (user.getFailedLoginAttempts() != 0 || user.getLockedUntil() != null) {
            user.setFailedLoginAttempts(0);
            user.setLockedUntil(null);
          }
        });
  }
}
