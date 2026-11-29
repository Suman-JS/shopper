package com.sumanjs.shopper.modules.auth;

import com.sumanjs.shopper.modules.mail.EmailService;
import com.sumanjs.shopper.modules.users.entity.Users;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthMailService {

  private final EmailService emailService;

  public void sendPasswordResetCode(Users user, String code) {
    send(
        user,
        "Reset your Shopper password",
        "Your Shopper password reset code is: "
            + code
            + "\n\nIt expires in "
            + OtpService.TTL.toMinutes()
            + " minutes."
            + "\nIf you did not request a password reset, you can ignore this email.");
  }

  public void sendVerificationCode(Users user, String code) {
    send(
        user,
        "Verify your Shopper email address",
        "Your Shopper verification code is: "
            + code
            + "\n\nIt expires in "
            + OtpService.TTL.toMinutes()
            + " minutes."
            + "\nIf you did not create an account, you can ignore this email.");
  }

  private void send(Users user, String subject, String body) {
    String message = "Hi " + user.getFirstName() + ",\n\n" + body + "\n\n- Shopper";
    try {
      emailService.send(user.getEmailAddress(), subject, message);
    } catch (RuntimeException ex) {
      log.error("Failed to send auth email (subject: {})", subject, ex);
    }
  }
}
