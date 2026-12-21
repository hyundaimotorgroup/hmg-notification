package com.hmg.notification.integration.api.webhook;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorMvcAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {ErrorMvcAutoConfiguration.class})
@ComponentScan(basePackages = "com.hmg.notification")
@EnableScheduling
public class HmgNotificationApplication {

  public static void main(String[] args) {
    SpringApplication.run(HmgNotificationApplication.class, args);
  }
}
