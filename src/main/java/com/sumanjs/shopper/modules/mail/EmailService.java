package com.sumanjs.shopper.modules.mail;

public interface EmailService {
  void send(String to, String subject, String body);
}
