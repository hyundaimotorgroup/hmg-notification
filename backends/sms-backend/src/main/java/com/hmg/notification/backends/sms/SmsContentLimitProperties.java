package com.hmg.notification.backends.sms;

import java.nio.charset.Charset;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "sms-content-limit")
public record SmsContentLimitProperties(
    Charset charset,
    Limit sms,
    Limit lms) {

  public record Limit(Integer title, Integer body) {

  }
}
