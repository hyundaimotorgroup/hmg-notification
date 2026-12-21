package com.hmg.notification.integration.api.sms.config;

import com.hmg.notification.integration.api.sms.config.validator.SmsTypeConverter;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {

  @Override
  public void addFormatters(FormatterRegistry registry) {
    registry.addConverter(new SmsTypeConverter());
  }
}
