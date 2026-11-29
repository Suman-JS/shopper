package com.sumanjs.shopper.modules.auth.dto;

import java.util.UUID;

public record RegisterResponse(
    UUID id,
    String firstName,
    String lastName,
    String emailAddress,
    String countryCode,
    String phoneNumber) {}
