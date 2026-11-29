package com.sumanjs.shopper.modules.auth.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class PasswordConfig {

  @Bean
  public PasswordEncoder passwordEncoder(
      @Value("${security.password.argon2.secret}") String secret) {
    return new PepperPasswordEncoder(secret);
  }
}
