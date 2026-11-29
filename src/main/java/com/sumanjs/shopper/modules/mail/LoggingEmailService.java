package com.sumanjs.shopper.modules.mail;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@ConditionalOnProperty(name = "app.mail.enabled", havingValue = "false", matchIfMissing = true)
public class LoggingEmailService implements EmailService {

  @Override
  public void send(String to, String subject, String body) {
    log.warn(
        "[DEV ONLY - MAIL_ENABLED is not true, email NOT sent] to={} subject={}\n{}",
        to,
        subject,
        body);
  }
}
