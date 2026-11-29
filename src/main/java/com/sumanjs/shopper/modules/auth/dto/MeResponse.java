package com.sumanjs.shopper.modules.auth.dto;

import com.sumanjs.shopper.common.enums.RolesEnum;
import com.sumanjs.shopper.modules.users.entity.Users;
import java.util.UUID;

public record MeResponse(
    UUID id,
    String firstName,
    String lastName,
    String emailAddress,
    String countryCode,
    String phoneNumber,
    RolesEnum role,
    boolean emailVerified) {

  public static MeResponse from(Users user) {
    return new MeResponse(
        user.getId(),
        user.getFirstName(),
        user.getLastName(),
        user.getEmailAddress(),
        user.getCountryCode(),
        user.getPhoneNumber(),
        user.getRole(),
        user.getEmailVerifiedAt() != null);
  }
}
