package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.common.response.InvalidTokenException;
import com.sumanjs.shopper.modules.auth.config.JWTService;
import com.sumanjs.shopper.modules.auth.config.JWTService.IssuedToken;
import com.sumanjs.shopper.modules.auth.config.UserPrincipal;
import com.sumanjs.shopper.modules.auth.dto.TokenResponse;
import com.sumanjs.shopper.modules.auth.entity.RefreshTokenEntity;
import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import com.sumanjs.shopper.modules.auth.repositories.RefreshTokenRepository;
import com.sumanjs.shopper.modules.users.entity.Users;
import io.jsonwebtoken.Claims;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.HexFormat;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RefreshTokenService {

  private static final String INVALID = "Invalid or expired token.";

  private static boolean hashMatches(String token, String expectedHash) {
    return MessageDigest.isEqual(
        sha256(token).getBytes(StandardCharsets.UTF_8),
        expectedHash.getBytes(StandardCharsets.UTF_8));
  }

  private static String sha256(String value) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      return HexFormat.of().formatHex(digest.digest(value.getBytes(StandardCharsets.UTF_8)));
    } catch (NoSuchAlgorithmException ex) {
      throw new IllegalStateException("SHA-256 is not available.", ex);
    }
  }

  private static UUID toUuid(String value) {
    try {
      return UUID.fromString(value);
    } catch (IllegalArgumentException ex) {
      throw new InvalidTokenException(INVALID);
    }
  }

  private final RefreshTokenRepository refreshTokenRepository;

  private final AuthRepository authRepository;

  private final JWTService jwtService;

  @Transactional
  public TokenResponse issueTokens(Users user) {
    return issue(user, UUID.randomUUID());
  }

  @Transactional
  public void revokeSession(String refreshToken, UUID userId) {
    Claims claims;
    try {
      claims = jwtService.parseRefreshToken(refreshToken);
    } catch (InvalidTokenException ex) {
      return;
    }

    refreshTokenRepository
        .findById(toUuid(claims.getId()))
        .filter(token -> token.getUserId().equals(userId))
        .ifPresent(
            token -> refreshTokenRepository.revokeFamily(token.getFamilyId(), Instant.now()));
  }

  @Transactional(noRollbackFor = InvalidTokenException.class)
  public TokenResponse rotate(String refreshToken) {
    Claims claims = jwtService.parseRefreshToken(refreshToken);
    UUID tokenId = toUuid(claims.getId());
    UUID userId = toUuid(claims.getSubject());

    RefreshTokenEntity stored =
        refreshTokenRepository
            .findById(tokenId)
            .orElseThrow(() -> new InvalidTokenException(INVALID));

    if (!stored.getUserId().equals(userId) || !hashMatches(refreshToken, stored.getTokenHash())) {
      throw new InvalidTokenException(INVALID);
    }

    Instant now = Instant.now();

    if (stored.getRevokedAt() != null) {
      refreshTokenRepository.revokeFamily(stored.getFamilyId(), now);
      throw new InvalidTokenException("Refresh token has already been used.");
    }

    if (!stored.getExpiresAt().isAfter(now)) {
      throw new InvalidTokenException(INVALID);
    }

    if (refreshTokenRepository.revokeIfActive(tokenId, now) == 0) {
      refreshTokenRepository.revokeFamily(stored.getFamilyId(), now);
      throw new InvalidTokenException("Refresh token has already been used.");
    }

    Users user = authRepository.findById(userId).filter(u -> u.getDeletedAt() == null).orElse(null);
    if (user == null) {
      refreshTokenRepository.revokeFamily(stored.getFamilyId(), now);
      throw new InvalidTokenException(INVALID);
    }

    UserPrincipal principal = new UserPrincipal(user);
    if (!principal.isEnabled() || !principal.isAccountNonLocked()) {
      refreshTokenRepository.revokeFamily(stored.getFamilyId(), now);
      throw new InvalidTokenException(INVALID);
    }

    return issue(user, stored.getFamilyId());
  }

  private TokenResponse issue(Users user, UUID familyId) {
    UUID tokenId = UUID.randomUUID();

    IssuedToken access = jwtService.generateAccessToken(user.getId());
    IssuedToken refresh = jwtService.generateRefreshToken(user.getId(), tokenId);

    RefreshTokenEntity entity = new RefreshTokenEntity();
    entity.setId(tokenId);
    entity.setUserId(user.getId());
    entity.setFamilyId(familyId);
    entity.setTokenHash(sha256(refresh.token()));
    entity.setExpiresAt(refresh.expiresAt());
    refreshTokenRepository.save(entity);

    return TokenResponse.of(access, refresh);
  }
}
