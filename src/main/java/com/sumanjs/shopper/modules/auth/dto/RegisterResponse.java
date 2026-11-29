package com.sumanjs.shopper.modules.auth.dto;

public record RegisterResponse(MeResponse user, long otpExpiresIn) {}
