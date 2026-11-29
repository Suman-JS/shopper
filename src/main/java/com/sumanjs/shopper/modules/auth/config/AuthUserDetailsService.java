package com.sumanjs.shopper.modules.auth.config;

import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthUserDetailsService implements UserDetailsService {

  private final AuthRepository authRepository;

  @Override
  public UserDetails loadUserByUsername(String emailAddress) throws UsernameNotFoundException {
    String email = emailAddress == null ? "" : emailAddress.trim().toLowerCase(Locale.ROOT);
    return authRepository
        .findByEmailAddress(email)
        .map(UserPrincipal::new)
        .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials."));
  }
}
