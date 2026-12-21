package com.hmg.notification.integration.batch.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.List;
import java.util.Map;

@ConfigurationProperties("notification.batch.quartz")
public record QuartzScheduleProperties(
        JobScheduleConfig smsScheduledMessage,
        JobScheduleConfig emailScheduledMessage,
        JobScheduleConfig pushScheduledMessage,
        JobScheduleConfig templateCache,
        JobScheduleConfig apiKeyCache,
        JobScheduleConfig billing
) {

    public record JobScheduleConfig(String cron, Map<String, Boolean> regions) {

        public List<String> enabledRegionKeys() {
            return regions.entrySet().stream()
                    .filter(Map.Entry::getValue)
                    .map(Map.Entry::getKey)
                    .toList();
        }
    }
}
