package com.hmg.notification.base.common.cache;

import com.github.benmanes.caffeine.cache.Caffeine;
import java.util.concurrent.TimeUnit;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@EnableCaching
@EnableConfigurationProperties(CaffeineCacheProperties.class)
@Configuration
public class CacheConfig {

  @Bean
  public Caffeine<Object, Object> caffeine(CaffeineCacheProperties caffeineCacheProperties) {
    return Caffeine.newBuilder()
        .expireAfterWrite(caffeineCacheProperties.ttlSeconds(), TimeUnit.SECONDS)
        .maximumSize(caffeineCacheProperties.cacheSize());
  }

  @Bean
  public Caffeine<Object, Object> longCaffeine(CaffeineCacheProperties caffeineCacheProperties) {
    return Caffeine.newBuilder()
        .expireAfterWrite(caffeineCacheProperties.longTtlSeconds(), TimeUnit.SECONDS)
        .maximumSize(caffeineCacheProperties.cacheSize());
  }

  @Primary
  @Bean
  public CacheManager cacheManager(Caffeine<Object, Object> caffeine) {
    CaffeineCacheManager cacheManager = new CaffeineCacheManager();
    cacheManager.setCaffeine(caffeine);

    return cacheManager;
  }

  @Bean
  public CacheManager longTermCacheManager(Caffeine<Object, Object> longCaffeine) {
    CaffeineCacheManager cacheManager = new CaffeineCacheManager();
    cacheManager.setCaffeine(longCaffeine);

    return cacheManager;
  }
}