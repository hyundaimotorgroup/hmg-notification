package com.hmg.notification.backends.notifier.config;

import com.hmg.notification.backends.notifier.ParallelismProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(ParallelismProperties.class)
public class ParallelConfig {

}
