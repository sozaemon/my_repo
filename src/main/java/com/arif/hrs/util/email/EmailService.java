package com.arif.hrs.util.email;

import java.io.File;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class EmailService {

  @Async
  public void sendEmail(String to, String subject, String body) {
    System.out.println("Sending email to " + to + " with subject " + subject + " and body " + body);
  }

  @Async
  public void sendEmail(String to, String subject, String body, File attachment) {
    System.out.println("Sending email to " + to + " with subject " + subject + " and body " + body + " and attachment "
        + attachment.getName());
  }
}
