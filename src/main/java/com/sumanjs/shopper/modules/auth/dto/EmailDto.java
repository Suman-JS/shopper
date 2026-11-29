package com.sumanjs.shopper.modules.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class EmailDto {
  @NotBlank(message = "Email is required")
  @Email(message = "Please provide a valid email address")
  @Size(max = 254, message = "Email must not exceed 254 characters")
  private String emailAddress;
}
