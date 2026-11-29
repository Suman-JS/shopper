package com.sumanjs.shopper.modules.auth.dto;

import com.sumanjs.shopper.common.decorators.ValidPhoneDetails;
import com.sumanjs.shopper.common.interfaces.PhoneDetails;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@ValidPhoneDetails
public class RegisterDto extends LoginDto implements PhoneDetails {

  @NotBlank(message = "First name is required.")
  @Size(min = 2, max = 50, message = "First name must be within 2 - 50 characters.")
  private String firstName;

  @NotBlank(message = "Last name is required.")
  @Size(min = 2, max = 50, message = "Last name must be within 2 - 50 characters.")
  private String lastName;

  private String countryCode;

  private String phoneNumber;
}
