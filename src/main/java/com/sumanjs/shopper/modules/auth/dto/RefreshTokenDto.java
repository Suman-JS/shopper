package com.sumanjs.shopper.modules.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RefreshTokenDto {
  @NotBlank(message = "Refresh token is required.")
  private String refreshToken;
}
