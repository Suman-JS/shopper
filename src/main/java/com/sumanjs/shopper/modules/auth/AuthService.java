package com.sumanjs.shopper.modules.auth;

import com.google.i18n.phonenumbers.NumberParseException;
import com.google.i18n.phonenumbers.PhoneNumberUtil;
import com.sumanjs.shopper.common.response.ResourceConflictException;
import com.sumanjs.shopper.modules.auth.config.UserPrincipal;
import com.sumanjs.shopper.modules.auth.dto.AuthResponse;
import com.sumanjs.shopper.modules.auth.dto.LoginDto;
import com.sumanjs.shopper.modules.auth.dto.MeResponse;
import com.sumanjs.shopper.modules.auth.dto.RefreshResponse;
import com.sumanjs.shopper.modules.auth.dto.RefreshTokenDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterDto;
import com.sumanjs.shopper.modules.auth.repositories.AuthRepository;
import com.sumanjs.shopper.modules.users.entity.Users;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value.trim();
  }

  private static String normalizeEmail(String email) {
    return email.trim().toLowerCase(Locale.ROOT);
  }

  private static String toE164(String countryCode, String phoneNumber) {
    PhoneNumberUtil util = PhoneNumberUtil.getInstance();
    try {
      String region = util.getRegionCodeForCountryCode(Integer.parseInt(countryCode.substring(1)));
      return util.format(util.parse(phoneNumber, region), PhoneNumberUtil.PhoneNumberFormat.E164);
    } catch (NumberParseException | NumberFormatException ex) {
      throw new IllegalArgumentException("Invalid phone details.", ex);
    }
  }

  private final AuthRepository authRepository;
  private final PasswordEncoder passwordEncoder;

  private final AuthenticationManager manager;

  private final LoginAttemptService loginAttemptService;

  private final RefreshTokenService refreshTokenService;

  public AuthResponse login(LoginDto loginDto) {
    String email = normalizeEmail(loginDto.getEmailAddress());

    Authentication authentication;
    try {
      authentication =
          manager.authenticate(
              new UsernamePasswordAuthenticationToken(email, loginDto.getPassword()));
    } catch (BadCredentialsException ex) {
      loginAttemptService.recordFailure(email);
      throw ex;
    }

    UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
    loginAttemptService.recordSuccess(principal.getId());
    return new AuthResponse(
        refreshTokenService.issueTokens(principal.getUser()), MeResponse.from(principal.getUser()));
  }

  public void logout(UserPrincipal principal, RefreshTokenDto refreshTokenDto) {
    refreshTokenService.revokeSession(refreshTokenDto.getRefreshToken(), principal.getId());
  }

  public MeResponse myProfile(UserPrincipal principal) {
    return MeResponse.from(principal.getUser());
  }

  public RefreshResponse refreshToken(RefreshTokenDto refreshTokenDto) {
    return new RefreshResponse(refreshTokenService.rotate(refreshTokenDto.getRefreshToken()));
  }

  @Transactional
  public AuthResponse registerUsers(RegisterDto registerDto) {
    String email = normalizeEmail(registerDto.getEmailAddress());
    String countryCode = blankToNull(registerDto.getCountryCode());
    String phoneNumber = blankToNull(registerDto.getPhoneNumber());
    String phone = countryCode == null ? null : toE164(countryCode, phoneNumber);

    if (authRepository.findByEmailAddress(email).isPresent()) {
      throw new ResourceConflictException("An account with this email address already exists.");
    }

    if (phone != null && authRepository.findByPhone(phone).isPresent()) {
      throw new ResourceConflictException("An account with this phone number already exists.");
    }

    Users user = new Users();
    user.setFirstName(registerDto.getFirstName().trim());
    user.setLastName(registerDto.getLastName().trim());
    user.setEmailAddress(email);
    user.setPasswordHash(passwordEncoder.encode(registerDto.getPassword()));
    user.setCountryCode(countryCode);
    user.setPhoneNumber(phoneNumber);
    user.setPhone(phone);

    Users saved = authRepository.saveAndFlush(user);
    return new AuthResponse(refreshTokenService.issueTokens(saved), MeResponse.from(saved));
  }
}
