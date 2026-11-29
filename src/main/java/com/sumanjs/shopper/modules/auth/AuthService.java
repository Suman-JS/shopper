package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.common.response.ResourceConflictException;
import com.sumanjs.shopper.modules.auth.config.JWTService;
import com.sumanjs.shopper.modules.auth.config.UserPrincipal;
import com.sumanjs.shopper.modules.auth.dto.LoginDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterResponse;
import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import com.sumanjs.shopper.modules.users.entity.Users;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {

  private final AuthRepository authRepository;
  private final PasswordEncoder passwordEncoder;
  private final AuthenticationManager manager;
  private final JWTService jwtService;

  public String forgetPassword() {
    return "";
  }

  @Override
  public UserDetails loadUserByUsername(String emailAddress) throws UsernameNotFoundException {
    Users user =
        authRepository
            .findByEmailAddress(emailAddress)
            .orElseThrow(() -> new UsernameNotFoundException("Invalid credentials."));
    return new UserPrincipal(user);
  }

  public String login(LoginDto loginDto) {
    Authentication authentication =
        manager.authenticate(
            new UsernamePasswordAuthenticationToken(
                loginDto.getEmailAddress(), loginDto.getPassword()));

    if (authentication.isAuthenticated()) {
      return jwtService.generateAccessToken(loginDto.getEmailAddress());
    }
    return "Failed";
  }

  public String logout() {
    return "";
  }

  public String myProfile() {
    return "";
  }

  public String refreshToken() {
    return "";
  }

  @Transactional
  public RegisterResponse registerUsers(RegisterDto registerDto) {
    String email = registerDto.getEmailAddress().trim().toLowerCase(Locale.ROOT);
    String phone = registerDto.getCountryCode() + registerDto.getPhoneNumber();

    if (authRepository.findByEmailAddress(email).isPresent()) {
      throw new ResourceConflictException("An account with this email address already exists.");
    }

    if (authRepository.findByPhone(phone).isPresent()) {
      throw new ResourceConflictException("An account with this phone number already exists.");
    }

    Users user = new Users();
    user.setFirstName(registerDto.getFirstName().trim());
    user.setLastName(registerDto.getLastName().trim());
    user.setEmailAddress(email);
    user.setPasswordHash(passwordEncoder.encode(registerDto.getPassword()));
    user.setCountryCode(registerDto.getCountryCode());
    user.setPhoneNumber(registerDto.getPhoneNumber());
    user.setPhone(phone);

    Users saved = authRepository.saveAndFlush(user);
    return new RegisterResponse(
        saved.getId(),
        saved.getFirstName(),
        saved.getLastName(),
        saved.getEmailAddress(),
        saved.getCountryCode(),
        saved.getPhoneNumber());
  }

  public String resetPassword() {
    return "";
  }
}
