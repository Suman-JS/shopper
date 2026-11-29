package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.common.decorators.Public;
import com.sumanjs.shopper.common.response.ApiResponse;
import com.sumanjs.shopper.modules.auth.dto.LoginDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterResponse;
import io.swagger.v3.oas.annotations.Operation;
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
@Tag(name = "Users", description = "APIs for managing user accounts")
public class AuthController {

  private final AuthService authService;

  @Public
  @PostMapping("/forget-password")
  public String forgetPassword() {
    return authService.forgetPassword();
  }

  @Public
  @Operation(summary = "Login with email and password")
  @PostMapping("/login")
  public String loginUser(@Valid @RequestBody LoginDto loginDto) {
    return authService.login(loginDto);
  }

  @PostMapping("/logout")
  public String logout() {
    return authService.logout();
  }

  @GetMapping("/me")
  public String myProfile() {
    return authService.myProfile();
  }

  @Public
  @PostMapping("/refresh")
  public String refreshToken() {
    return authService.refreshToken();
  }

  @Public
  @PostMapping("/register")
  public ResponseEntity<ApiResponse<RegisterResponse>> registerUser(
      @Valid @RequestBody RegisterDto registerDto) {
    return ApiResponse.created(
        "Account registered successfully.", authService.registerUsers(registerDto));
  }

  @Public
  @PostMapping("/reset-password")
  public String resetPassword() {
    return authService.resetPassword();
  }
}
