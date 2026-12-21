package com.hmg.notification.integration.api.send;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.hmg.notification")
public class SendCollectorApplication {

  public static void main(String[] args) {
    SpringApplication.run(SendCollectorApplication.class, args);
  }
}
