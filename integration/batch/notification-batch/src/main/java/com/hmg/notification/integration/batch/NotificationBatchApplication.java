package com.hmg.notification.integration.batch;

import com.hmg.notification.infra.datasource.rdbms.TransactionRoutingDataSourceConfig;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurationExcludeFilter;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.TypeExcludeFilter;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;

@SpringBootApplication(excludeName = "com.hmg.notification.infra.datasource.rdbms")
@ComponentScan(
        basePackages = "com.hmg.notification",
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.CUSTOM, classes = TypeExcludeFilter.class),
                @ComponentScan.Filter(type = FilterType.CUSTOM, classes = AutoConfigurationExcludeFilter.class),
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = TransactionRoutingDataSourceConfig.class)
        }
)
public class NotificationBatchApplication {

    public static void main(String[] args) {
        SpringApplication.run(NotificationBatchApplication.class, args);
    }
}
