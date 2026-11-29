package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.common.response.InvalidOtpException;
import com.sumanjs.shopper.modules.auth.entity.OtpEntity;
import com.sumanjs.shopper.modules.auth.enums.OtpPurposeEnum;
import com.sumanjs.shopper.modules.auth.repositories.OtpRepository;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.HexFormat;
import java.util.Optional;
import java.util.UUID;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OtpService {

  public static final Duration TTL = Duration.ofMinutes(10);
  static final Duration RESEND_COOLDOWN = Duration.ofSeconds(60);
  static final int MAX_ATTEMPTS = 5;

  private static final String HMAC = "HmacSHA256";

  private final OtpRepository otpRepository;
  private final byte[] secret;
  private final SecureRandom random = new SecureRandom();

  public OtpService(
      OtpRepository otpRepository, @Value("${security.password.argon2.secret}") String secret) {
    this.otpRepository = otpRepository;
    this.secret = secret.getBytes(StandardCharsets.UTF_8);
  }

  @Transactional
  public Optional<String> issue(UUID userId, OtpPurposeEnum purpose) {
    Instant now = Instant.now();

    boolean tooSoon =
        otpRepository
            .findFirstByUserIdAndPurposeOrderByCreatedAtDesc(userId, purpose)
            .map(last -> last.getCreatedAt().plus(RESEND_COOLDOWN).isAfter(now))
            .orElse(false);
    if (tooSoon) {
      return Optional.empty();
    }

    otpRepository.deleteAllFor(userId, purpose);

    String code = String.format("%06d", random.nextInt(1_000_000));

    OtpEntity otp = new OtpEntity();
    otp.setId(UUID.randomUUID());
    otp.setUserId(userId);
    otp.setPurpose(purpose);
    otp.setCodeHash(hash(userId, purpose, code));
    otp.setAttempts(0);
    otp.setCreatedAt(now);
    otp.setExpiresAt(now.plus(TTL));
    otpRepository.save(otp);

    return Optional.of(code);
  }

  @Transactional(noRollbackFor = InvalidOtpException.class)
  public void verify(UUID userId, OtpPurposeEnum purpose, String code) {
    Instant now = Instant.now();

    OtpEntity otp =
        otpRepository
            .findFirstByUserIdAndPurposeOrderByCreatedAtDesc(userId, purpose)
            .orElseThrow(InvalidOtpException::new);

    if (otp.getConsumedAt() != null || !otp.getExpiresAt().isAfter(now)) {
      throw new InvalidOtpException();
    }

    if (otpRepository.registerAttempt(otp.getId(), MAX_ATTEMPTS) == 0) {
      throw new InvalidOtpException();
    }

    boolean matches =
        MessageDigest.isEqual(
            hash(userId, purpose, code).getBytes(StandardCharsets.UTF_8),
            otp.getCodeHash().getBytes(StandardCharsets.UTF_8));
    if (!matches) {
      throw new InvalidOtpException();
    }

    if (otpRepository.consume(otp.getId(), now) == 0) {
      throw new InvalidOtpException();
    }
  }

  private String hash(UUID userId, OtpPurposeEnum purpose, String code) {
    try {
      Mac mac = Mac.getInstance(HMAC);
      mac.init(new SecretKeySpec(secret, HMAC));
      byte[] digest =
          mac.doFinal(
              ("otp:" + userId + ":" + purpose + ":" + code).getBytes(StandardCharsets.UTF_8));
      return HexFormat.of().formatHex(digest);
    } catch (GeneralSecurityException ex) {
      throw new IllegalStateException("Unable to hash verification code.", ex);
    }
  }
}
