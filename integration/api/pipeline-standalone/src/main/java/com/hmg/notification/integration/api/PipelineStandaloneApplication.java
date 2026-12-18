package com.hmg.notification.integration.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorMvcAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication(exclude = {ErrorMvcAutoConfiguration.class})
@ComponentScan(basePackages = "com.hmg.notification")
@EnableScheduling
public class PipelineStandaloneApplication {

  public static void main(String[] args) {
    SpringApplication.run(PipelineStandaloneApplication.class);
  }
}
