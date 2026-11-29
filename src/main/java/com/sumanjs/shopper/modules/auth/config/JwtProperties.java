package com.sumanjs.shopper.modules.auth.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Getter
@Setter
@ConfigurationProperties(prefix = "app.jwt")
public class JwtProperties {

  private String accessSecret;
  private String refreshSecret;

  private long accessExpiration;
  private long refreshExpiration;
}
