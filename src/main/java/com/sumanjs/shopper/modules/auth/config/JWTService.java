package com.sumanjs.shopper.modules.auth.config;

import com.sumanjs.shopper.common.response.InvalidTokenException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import javax.crypto.SecretKey;
import org.springframework.stereotype.Service;

@Service
public class JWTService {
  public record IssuedToken(String token, Instant issuedAt, Instant expiresAt) {
    public long expiresInSeconds() {
      return expiresAt.getEpochSecond() - issuedAt.getEpochSecond();
    }
  }

  private static final String TYPE_CLAIM = "type";
  private static final String ACCESS_TYPE = "access";
  private static final String REFRESH_TYPE = "refresh";

  private static final int MIN_SECRET_BYTES = 32;

  private static SecretKey buildKey(String secret, String envName) {
    if (secret == null || secret.isBlank() || secret.startsWith("${")) {
      throw new IllegalStateException(
          envName
              + " is not set. Add it to your .env file (see .env.example), e.g. "
              + "`"
              + envName
              + "=$(openssl rand -hex 32)`.");
    }
    if (secret.getBytes(StandardCharsets.UTF_8).length < MIN_SECRET_BYTES) {
      throw new IllegalStateException(
          envName + " must be at least " + MIN_SECRET_BYTES + " characters long.");
    }
    return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
  }

  private final JwtProperties jwtProperties;

  private final SecretKey accessKey;

  private final SecretKey refreshKey;

  public JWTService(JwtProperties jwtProperties) {
    this.jwtProperties = jwtProperties;
    this.accessKey = buildKey(jwtProperties.getAccessSecret(), "JWT_ACCESS_SECRET");
    this.refreshKey = buildKey(jwtProperties.getRefreshSecret(), "JWT_REFRESH_SECRET");

    if (jwtProperties.getAccessSecret().equals(jwtProperties.getRefreshSecret())) {
      throw new IllegalStateException(
          "app.jwt.access-secret and app.jwt.refresh-secret must be different.");
    }
    if (jwtProperties.getAccessExpiration() <= 0 || jwtProperties.getRefreshExpiration() <= 0) {
      throw new IllegalStateException("JWT expiration values must be greater than zero.");
    }
  }

  public IssuedToken generateAccessToken(UUID userId) {
    return generate(
        userId, UUID.randomUUID(), ACCESS_TYPE, accessKey, jwtProperties.getAccessExpiration());
  }

  public IssuedToken generateRefreshToken(UUID userId, UUID tokenId) {
    return generate(
        userId, tokenId, REFRESH_TYPE, refreshKey, jwtProperties.getRefreshExpiration());
  }

  public Claims parseAccessToken(String token) {
    return parse(token, accessKey, ACCESS_TYPE);
  }

  public Claims parseRefreshToken(String token) {
    return parse(token, refreshKey, REFRESH_TYPE);
  }

  private IssuedToken generate(
      UUID userId, UUID tokenId, String type, SecretKey key, long expirationMillis) {
    Instant issuedAt = Instant.now().truncatedTo(ChronoUnit.SECONDS);
    Instant expiresAt = issuedAt.plusMillis(expirationMillis);

    String token =
        Jwts.builder()
            .id(tokenId.toString())
            .subject(userId.toString())
            .claim(TYPE_CLAIM, type)
            .issuedAt(Date.from(issuedAt))
            .expiration(Date.from(expiresAt))
            .signWith(key)
            .compact();

    return new IssuedToken(token, issuedAt, expiresAt);
  }

  private Claims parse(String token, SecretKey key, String expectedType) {
    Claims claims;
    try {
      claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    } catch (JwtException | IllegalArgumentException ex) {
      throw new InvalidTokenException("Invalid or expired token.");
    }

    if (!expectedType.equals(claims.get(TYPE_CLAIM, String.class))
        || claims.getSubject() == null
        || claims.getId() == null) {
      throw new InvalidTokenException("Invalid or expired token.");
    }
    return claims;
  }
}
