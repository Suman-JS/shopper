package com.sumanjs.shopper.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginDto {
  @NotBlank(message = "Email is required")
  @Email(message = "Please provide a valid email address")
  @Size(max = 254, message = "Email must not exceed 254 characters")
  private String emailAddress;

  @NotBlank(message = "Password is required.")
  @Size(max = 255, message = "Password must not exceed 255 characters")
  private String password;
}
