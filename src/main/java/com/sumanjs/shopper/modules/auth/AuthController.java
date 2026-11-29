package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.common.decorators.CurrentUser;
import com.sumanjs.shopper.common.decorators.Public;
import com.sumanjs.shopper.common.response.ApiResponse;
import com.sumanjs.shopper.modules.auth.config.UserPrincipal;
import com.sumanjs.shopper.modules.auth.dto.AuthResponse;
import com.sumanjs.shopper.modules.auth.dto.EmailDto;
import com.sumanjs.shopper.modules.auth.dto.LoginDto;
import com.sumanjs.shopper.modules.auth.dto.MeResponse;
import com.sumanjs.shopper.modules.auth.dto.RefreshResponse;
import com.sumanjs.shopper.modules.auth.dto.RefreshTokenDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterResponse;
import com.sumanjs.shopper.modules.auth.dto.ResetPasswordDto;
import com.sumanjs.shopper.modules.auth.dto.VerifyEmailDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Registration, verification, login and token management")
public class AuthController {

  private final AuthService authService;

  @Public
  @Operation(summary = "Email a password reset code")
  @PostMapping("/forget-password")
  public ResponseEntity<ApiResponse<Void>> forgetPassword(@Valid @RequestBody EmailDto dto) {
    authService.forgetPassword(dto);
    return ApiResponse.ok(
        "If an account exists for this email, a password reset code has been sent.", null);
  }

  @Public
  @Operation(summary = "Login with email and password; returns tokens and the user")
  @PostMapping("/login")
  public ResponseEntity<ApiResponse<AuthResponse>> loginUser(
      @Valid @RequestBody LoginDto loginDto) {
    return ApiResponse.ok("Login successful.", authService.login(loginDto));
  }

  @Operation(summary = "Revoke the session that the given refresh token belongs to")
  @SecurityRequirement(name = "bearerAuth")
  @PostMapping("/logout")
  public ResponseEntity<ApiResponse<Void>> logout(
      @CurrentUser UserPrincipal principal, @Valid @RequestBody RefreshTokenDto refreshTokenDto) {
    authService.logout(principal, refreshTokenDto);
    return ApiResponse.ok("Logged out successfully.", null);
  }

  @Operation(summary = "Get the authenticated user's profile")
  @SecurityRequirement(name = "bearerAuth")
  @GetMapping("/me")
  public ResponseEntity<ApiResponse<MeResponse>> myProfile(@CurrentUser UserPrincipal principal) {
    return ApiResponse.ok("Profile fetched successfully.", authService.myProfile(principal));
  }

  @Public
  @Operation(summary = "Exchange a refresh token for a new token pair")
  @PostMapping("/refresh")
  public ResponseEntity<ApiResponse<RefreshResponse>> refreshToken(
      @Valid @RequestBody RefreshTokenDto refreshTokenDto) {
    return ApiResponse.ok(
        "Token refreshed successfully.", authService.refreshToken(refreshTokenDto));
  }

  @Public
  @Operation(summary = "Register; a 6-digit verification code is emailed (no tokens yet)")
  @PostMapping("/register")
  public ResponseEntity<ApiResponse<RegisterResponse>> registerUser(
      @Valid @RequestBody RegisterDto registerDto) {
    return ApiResponse.created(
        "Account registered. A verification code has been sent to your email.",
        authService.registerUsers(registerDto));
  }

  @Public
  @Operation(summary = "Send a new email verification code (max once per minute)")
  @PostMapping("/resend-verification")
  public ResponseEntity<ApiResponse<Void>> resendVerification(@Valid @RequestBody EmailDto dto) {
    authService.resendVerification(dto);
    return ApiResponse.ok(
        "If an unverified account exists for this email, a new verification code has been sent.",
        null);
  }

  @Public
  @Operation(summary = "Reset the password with the emailed code; signs out all sessions")
  @PostMapping("/reset-password")
  public ResponseEntity<ApiResponse<Void>> resetPassword(@Valid @RequestBody ResetPasswordDto dto) {
    authService.resetPassword(dto);
    return ApiResponse.ok("Password reset successfully. Please log in again.", null);
  }

  @Public
  @Operation(summary = "Verify the email OTP; completes registration and returns tokens")
  @PostMapping("/verify-email")
  public ResponseEntity<ApiResponse<AuthResponse>> verifyEmail(
      @Valid @RequestBody VerifyEmailDto dto) {
    return ApiResponse.ok("Email verified successfully.", authService.verifyEmail(dto));
  }
}
