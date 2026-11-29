package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.common.decorators.Public;
import com.sumanjs.shopper.common.response.ApiResponse;
import com.sumanjs.shopper.modules.auth.dto.RegisterDto;
import com.sumanjs.shopper.modules.auth.dto.RegisterResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Users", description = "APIs for managing user accounts")
public class AuthController {

  private final AuthService authService;

  @Public
  @PostMapping("/register")
  public ResponseEntity<ApiResponse<RegisterResponse>> registerUser(
      @Valid @RequestBody RegisterDto registerDto) {
    return ApiResponse.created("Account registered successfully.", authService.registerUsers(registerDto));
  }

  @PostMapping("/forget-password")
  public String forgetPassword() { return authService.forgetPassword(); }

  @PostMapping("/login")
  public String loginUser() { return authService.login(); }

  @PostMapping("/logout")
  public String logout() { return authService.logout(); }

  @GetMapping("/me")
  public String myProfile() { return authService.myProfile(); }

  @PostMapping("/refresh")
  public String refreshToken() { return authService.refreshToken(); }

  @PostMapping("/reset-password")
  public String resetPassword() { return authService.resetPassword(); }
}
