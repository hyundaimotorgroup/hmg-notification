package com.hmg.notification.infra.datasource.redis.config;

import static com.hmg.notification.base.common.utils.LambdaUtils.toMap;

import com.hmg.notification.base.common.utils.LambdaUtils;
import io.lettuce.core.SocketOptions;
import io.lettuce.core.cluster.ClusterClientOptions;
import io.lettuce.core.cluster.ClusterTopologyRefreshOptions;
import java.time.Duration;
import java.util.Map;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.pool2.impl.GenericObjectPoolConfig;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.data.redis.autoconfigure.DataRedisProperties;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisClusterConfiguration;
import org.springframework.data.redis.connection.RedisClusterNode;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisNode;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettucePoolingClientConfiguration;
import org.springframework.data.redis.core.StringRedisTemplate;

@Configuration
@EnableConfigurationProperties(GlobalOtherCacheProperties.class)
public class GlobalOtherCacheConfig {

  @Bean("globalOtherRedisConnectionFactories")
  public Map<String, RedisConnectionFactory> globalOtherRedisConnectionFactories(
      final GlobalOtherCacheProperties globalOtherCacheProperties,
      final LettuceConnectionFactory lettuceConnectionFactory) {
    if (MapUtils.isEmpty(globalOtherCacheProperties.getOtherClusters())) {
      return Map.of();
    }
    return globalOtherCacheProperties.getOtherClusters().entrySet().stream()
        .map(LambdaUtils::tuples)
        .collect(toMap(properties ->
            createRedisConnectionFactory(properties, lettuceConnectionFactory)));
  }

  private RedisConnectionFactory createRedisConnectionFactory(
      final DataRedisProperties properties, final LettuceConnectionFactory lettuceConnectionFactory) {
    final var configuration = new RedisClusterConfiguration();
    final var nodes = properties.getCluster().getNodes().stream()
        .map(node -> {
          final var connection = StringUtils.split(node, ":");
          return (RedisNode) new RedisClusterNode(connection[0], Integer.parseInt(connection[1]));
        })
        .toList();
    configuration.setClusterNodes(nodes);

    if (StringUtils.isNotBlank(properties.getUsername())) {
      configuration.setUsername(properties.getUsername());
    }

    if (StringUtils.isNotBlank(properties.getPassword())) {
      configuration.setPassword(properties.getPassword());
    }

    final var clientConfiguration = createClientConfiguration(properties);

    final var lettuceFactory = new LettuceConnectionFactory(
        configuration,
        clientConfiguration);
    lettuceFactory.start();

    return lettuceFactory;
  }

  @Bean("globalOtherRedisTemplates")
  public Map<String, StringRedisTemplate> globalOtherRedisTemplates(
      @Qualifier("globalOtherRedisConnectionFactories") final Map<String, RedisConnectionFactory> globalOtherRedisConnectionFactories) {
    return globalOtherRedisConnectionFactories.entrySet().stream()
        .map(LambdaUtils::tuples)
        .collect(toMap(StringRedisTemplate::new));
  }

  private LettucePoolingClientConfiguration createClientConfiguration(
      final DataRedisProperties properties) {
    int maxDirection = properties.getCluster().getMaxRedirects() == null ? 5
        : properties.getCluster().getMaxRedirects();

    var socketOptionsBuilder = SocketOptions.builder()
        .keepAlive(true);

    if (properties.getConnectTimeout() != null) {
      socketOptionsBuilder.connectTimeout(properties.getConnectTimeout());
    }

    var clusterTopologyRefreshOptionsBuilder = ClusterTopologyRefreshOptions
        .builder()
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

    var poolConfig = createGenericPoolConfig(properties);

    var clientConfigBuilder = LettucePoolingClientConfiguration.builder()
        .poolConfig(poolConfig)
        .clientOptions(clusterClientOptions);

    if (properties.getSsl().isEnabled()) {
      clientConfigBuilder.useSsl();
    }
    if (properties.getTimeout() != null) {
      clientConfigBuilder.commandTimeout(properties.getTimeout());
    }

    return clientConfigBuilder.build();
  }

  private GenericObjectPoolConfig createGenericPoolConfig(DataRedisProperties properties) {
    var poolConfig = new GenericObjectPoolConfig();
    poolConfig.setMaxTotal(properties.getLettuce().getPool().getMaxActive());
    poolConfig.setMaxIdle(properties.getLettuce().getPool().getMaxIdle());
    poolConfig.setMinIdle(properties.getLettuce().getPool().getMinIdle());
    poolConfig.setMaxWait(
        Duration.ofMillis(properties.getLettuce().getPool().getMaxWait().toMillis()));
    return poolConfig;
  }
}
