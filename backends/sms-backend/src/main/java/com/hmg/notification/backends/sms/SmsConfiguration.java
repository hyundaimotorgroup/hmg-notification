package com.hmg.notification.backends.sms;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(SmsContentLimitProperties.class)
public class SmsConfiguration {

}
