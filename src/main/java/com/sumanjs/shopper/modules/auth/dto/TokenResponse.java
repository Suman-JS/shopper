package com.sumanjs.shopper.modules.auth.dto;

import com.sumanjs.shopper.modules.auth.config.JWTService.IssuedToken;

public record TokenResponse(
    String accessToken,
    String refreshToken,
    String tokenType,
    long expiresIn,
    long refreshExpiresIn) {

  public static TokenResponse of(IssuedToken access, IssuedToken refresh) {
    return new TokenResponse(
        access.token(),
        refresh.token(),
        "Bearer",
        access.expiresInSeconds(),
        refresh.expiresInSeconds());
  }
}
