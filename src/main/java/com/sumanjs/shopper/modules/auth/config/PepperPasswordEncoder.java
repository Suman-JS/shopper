package com.sumanjs.shopper.modules.auth.config;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;
import org.springframework.security.crypto.argon2.Argon2PasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

public class PepperPasswordEncoder implements PasswordEncoder {

  private final Argon2PasswordEncoder delegate;
  private final byte[] pepper;

  public PepperPasswordEncoder(String secret) {
    if (secret == null || secret.length() < 32) {
      throw new IllegalArgumentException("Password pepper must contain at least 32 characters.");
    }

    this.pepper = secret.getBytes(StandardCharsets.UTF_8);

    this.delegate = new Argon2PasswordEncoder(16, 32, 1, 16384, 2);
  }

  @Override
  public String encode(CharSequence rawPassword) {
    return delegate.encode(applyPepper(rawPassword));
  }

  @Override
  public boolean matches(CharSequence rawPassword, String encodedPassword) {
    return delegate.matches(applyPepper(rawPassword), encodedPassword);
  }

  private String applyPepper(CharSequence rawPassword) {
    try {
      MessageDigest digest = MessageDigest.getInstance("SHA-256");
      digest.update(pepper);
      digest.update((byte) 0);

      byte[] result = digest.digest(rawPassword.toString().getBytes(StandardCharsets.UTF_8));

      return Base64.getEncoder().encodeToString(result);

    } catch (Exception ex) {
      throw new IllegalStateException("Unable to process password.", ex);
    }
  }
}
