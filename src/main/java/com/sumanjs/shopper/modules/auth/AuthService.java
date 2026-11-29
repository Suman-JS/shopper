package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.modules.auth.config.UserPrincipal;
import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import com.sumanjs.shopper.modules.users.entity.Users;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {

  private final AuthRepository authRepository;

  @Override
  public UserDetails loadUserByUsername(String emailAddress) throws UsernameNotFoundException {
    Users user =
        authRepository
            .findByEmailAddress(emailAddress)
            .orElseThrow(() ->
                new UsernameNotFoundException(
                    "Invalid credentials. Please check your email and password"));

    return new UserPrincipal(user);
  }
}
