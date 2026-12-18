package com.hmg.notification.integration.mock.api.csp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.hmg.notification")
public class CspMockServerApplication {

  public static void main(String[] args) {
    SpringApplication.run(CspMockServerApplication.class);
  }
}
