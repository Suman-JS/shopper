package com.sumanjs.shopper.common.response;

public class InvalidOtpException extends RuntimeException {
  public InvalidOtpException() {
    super("Invalid or expired verification code.");
  }
}
