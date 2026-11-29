package com.sumanjs.shopper.modules.auth.config;

import com.sumanjs.shopper.common.enums.StatusEnum;
import com.sumanjs.shopper.modules.users.entity.Users;
import java.time.Instant;
import java.util.Collection;
import java.util.Collections;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

@RequiredArgsConstructor
public class UserPrincipal implements UserDetails {

  private final Users user;

  public UUID getId() {
    return user.getId();
  }

  public Users getUser() {
    return user;
  }

  @Override
  public Collection<? extends GrantedAuthority> getAuthorities() {
    return Collections.singleton(new SimpleGrantedAuthority("ROLE_" + user.getRole().name()));
  }

  @Override
  public String getPassword() {
    return user.getPasswordHash();
  }

  @Override
  public String getUsername() {
    return user.getEmailAddress();
  }

  @Override
  public boolean isAccountNonExpired() {
    return true;
  }

  @Override
  public boolean isAccountNonLocked() {
    return user.getStatus() != StatusEnum.SUSPENDED
        && user.getDeletedAt() == null
        && (user.getLockedUntil() == null || !user.getLockedUntil().isAfter(Instant.now()));
  }

  @Override
  public boolean isCredentialsNonExpired() {
    return true;
  }

  @Override
  public boolean isEnabled() {
    return user.getStatus() == StatusEnum.ACTIVE && user.getDeletedAt() == null;
  }
}
