package com.sumanjs.shopper.modules.auth.dto;

import com.sumanjs.shopper.common.decorators.StrongPassword;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ResetPasswordDto {
  @NotBlank(message = "Email is required")
  @Email(message = "Please provide a valid email address")
  @Size(max = 254, message = "Email must not exceed 254 characters")
  private String emailAddress;

  @NotBlank(message = "Verification code is required.")
  @Pattern(regexp = "^\\d{6}$", message = "Verification code must be 6 digits.")
  private String otp;

  @NotBlank(message = "New password is required.")
  @StrongPassword
  private String newPassword;
}
