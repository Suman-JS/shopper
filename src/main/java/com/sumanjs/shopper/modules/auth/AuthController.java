package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.common.decorators.CurrentUser;
import com.sumanjs.shopper.common.decorators.Public;
import com.sumanjs.shopper.common.response.ApiResponse;
import com.sumanjs.shopper.modules.auth.config.UserPrincipal;
import com.sumanjs.shopper.modules.auth.dto.AuthResponse;
import com.sumanjs.shopper.modules.auth.dto.LoginDto;
import com.sumanjs.shopper.modules.auth.dto.MeResponse;
import com.sumanjs.shopper.modules.auth.dto.RefreshResponse;
import com.sumanjs.shopper.modules.auth.dto.RefreshTokenDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Auth", description = "Registration, login and token management")
public class AuthController {

  private final AuthService authService;

  @Public
  @Operation(summary = "Request a password reset (not implemented yet)")
  @PostMapping("/forget-password")
  public ResponseEntity<ApiResponse.ErrorResponse> forgetPassword() {
    return ApiResponse.error(HttpStatus.NOT_IMPLEMENTED, "Password reset is not available yet.");
  }

  @Public
  @Operation(summary = "Login with email and password; returns access and refresh tokens")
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
  @Operation(summary = "Exchange a refresh token for a new access and refresh token pair")
  @PostMapping("/refresh")
  public ResponseEntity<ApiResponse<RefreshResponse>> refreshToken(
      @Valid @RequestBody RefreshTokenDto refreshTokenDto) {
    return ApiResponse.ok(
        "Token refreshed successfully.", authService.refreshToken(refreshTokenDto));
  }

  @Public
  @Operation(summary = "Register a new account")
  @PostMapping("/register")
  public ResponseEntity<ApiResponse<AuthResponse>> registerUser(
      @Valid @RequestBody RegisterDto registerDto) {
    return ApiResponse.created(
        "Account registered successfully.", authService.registerUsers(registerDto));
  }

  @Public
  @Operation(summary = "Reset a password with a reset token (not implemented yet)")
  @PostMapping("/reset-password")
  public ResponseEntity<ApiResponse.ErrorResponse> resetPassword() {
    return ApiResponse.error(HttpStatus.NOT_IMPLEMENTED, "Password reset is not available yet.");
  }
}
