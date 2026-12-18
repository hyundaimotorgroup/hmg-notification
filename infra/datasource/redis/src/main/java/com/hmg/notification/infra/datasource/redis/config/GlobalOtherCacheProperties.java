package com.hmg.notification.infra.datasource.redis.config;

import java.util.Map;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.data.redis.autoconfigure.DataRedisProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.NestedConfigurationProperty;

@ConfigurationProperties("spring.data.redis-others")
@Getter
@Setter
@AllArgsConstructor
public class GlobalOtherCacheProperties {

  @NestedConfigurationProperty
  private Map<String, DataRedisProperties> otherClusters;
}
