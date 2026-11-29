package com.sumanjs.shopper.modules.auth.config;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JWTService {
  private final JwtProperties jwtProperties;

  public String generateAccessToken(String email) {
    return generateToken(email, getAccessKey(), jwtProperties.getAccessExpiration());
  }

  public String generateRefreshToken(String email) {
    return generateToken(email, getRefreshKey(), jwtProperties.getRefreshExpiration());
  }

  private String generateToken(String email, SecretKey key, long expiration) {

    Date issuedAt = new Date();
    Date expiresAt = new Date(issuedAt.getTime() + expiration);

    Map<String, Object> claims = new HashMap<>();

    return Jwts.builder()
        .claims()
        .add(claims)
        .subject(email)
        .issuedAt(issuedAt)
        .expiration(expiresAt)
        .and()
        .signWith(key)
        .compact();
  }

  private SecretKey getAccessKey() {
    return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.getAccessSecret()));
  }

  private SecretKey getRefreshKey() {
    return Keys.hmacShaKeyFor(Decoders.BASE64.decode(jwtProperties.getRefreshSecret()));
  }
}
