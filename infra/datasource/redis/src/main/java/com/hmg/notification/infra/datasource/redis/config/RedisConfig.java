package com.hmg.notification.infra.datasource.redis.config;

import io.lettuce.core.SocketOptions;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import java.time.Duration;
import lombok.RequiredArgsConstructor;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.boot.data.redis.autoconfigure.DataRedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.data.redis.connection.RedisClusterConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;

@Configuration
@RequiredArgsConstructor
public class RedisConfig {

  private final DataRedisProperties properties;

  @Bean
  @Profile("!test")
  public LettuceConnectionFactory redisConnectionFactory() {
    int maxDirection = properties.getCluster().getMaxRedirects() == null ? 5
        : properties.getCluster().getMaxRedirects();

    var socketOptionsBuilder = SocketOptions.builder()
        .keepAlive(true);

    if (properties.getConnectTimeout() != null) {
      socketOptionsBuilder.connectTimeout(properties.getConnectTimeout());
    }

    var clusterTopologyRefreshOptionsBuilder = ClusterTopologyRefreshOptions
        .builder()
        .enablePeriodicRefresh(true)
        .dynamicRefreshSources(true)
        .enableAllAdaptiveRefreshTriggers();

    if (properties.getLettuce().getCluster().getRefresh().getPeriod() != null) {
      clusterTopologyRefreshOptionsBuilder
          .enablePeriodicRefresh(properties.getLettuce().getCluster().getRefresh().getPeriod());
    }

    ClusterClientOptions clusterClientOptions = ClusterClientOptions
        .builder()
        .pingBeforeActivateConnection(true)
        .autoReconnect(true)
        .socketOptions(socketOptionsBuilder.build())
        .topologyRefreshOptions(clusterTopologyRefreshOptionsBuilder.build())
        .maxRedirects(maxDirection)
        .build();

    var poolConfig = getGenericPoolConfig();

    var clientConfigBuilder = LettucePoolingClientConfiguration.builder()
        .poolConfig(poolConfig)
        .clientOptions(clusterClientOptions);

    if (properties.getSsl().isEnabled()) {
      clientConfigBuilder.useSsl();
    }
    if (properties.getTimeout() != null) {
      clientConfigBuilder.commandTimeout(properties.getTimeout());
    }

    RedisClusterConfiguration clusterConfig = new RedisClusterConfiguration(
        properties.getCluster().getNodes());
    clusterConfig.setMaxRedirects(maxDirection);
    clusterConfig.setPassword(properties.getPassword());
    clusterConfig.setUsername(properties.getUsername());

    LettuceConnectionFactory factory = new LettuceConnectionFactory(clusterConfig,
        clientConfigBuilder.build());
    factory.setValidateConnection(false);

    return factory;
  }

  private GenericObjectPoolConfig getGenericPoolConfig() {
    var poolConfig = new GenericObjectPoolConfig();
    poolConfig.setMaxTotal(properties.getLettuce().getPool().getMaxActive());
    poolConfig.setMaxIdle(properties.getLettuce().getPool().getMaxIdle());
    poolConfig.setMinIdle(properties.getLettuce().getPool().getMinIdle());
    poolConfig.setMaxWait(
        Duration.ofMillis(properties.getLettuce().getPool().getMaxWait().toMillis()));
    return poolConfig;
  }

}
