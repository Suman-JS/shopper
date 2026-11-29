package com.sumanjs.shopper.common.response;

public class EmailNotVerifiedException extends RuntimeException {
  public EmailNotVerifiedException() {
    super("Email address is not verified. Please verify your email to continue.");
  }
}
