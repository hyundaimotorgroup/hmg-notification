package com.hmg.notification.integration.api.kakaotalk.controller;

import com.hmg.notification.integration.api.kakaotalk.HmgNotificationApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.webmvc.autoconfigure.error.ErrorMvcAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScan.Filter;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication(exclude = {ErrorMvcAutoConfiguration.class})
@ComponentScan(
    basePackages = "com.hmg.notification.integration.api.kakaotalk",
    excludeFilters = @Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = HmgNotificationApplication.class
    )
)
class TestHmgNotificationApplication {
}