package com.hmg.notification.integration.batch.notification;

import com.hmg.notification.integration.batch.notification.parameter.DateTimeJobParameter;
import org.springframework.batch.core.configuration.annotation.JobScope;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(value = "notificationJobParameterConfig", proxyBeanMethods = false)
public class JobParameterConfig {

    @Bean
    @JobScope
    public DateTimeJobParameter dateTimeJobParameter() {
        return new DateTimeJobParameter();
    }
}
