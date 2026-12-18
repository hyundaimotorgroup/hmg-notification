package com.hmg.notification.base.common.cache;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("caffeine")
public record CaffeineCacheProperties(
    Long ttlSeconds,
    Long cacheSize,
    Long longTtlSeconds
) {

}
