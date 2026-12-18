package com.hmg.notification.integration.api.kakaotalk.config;

import java.util.concurrent.atomic.AtomicReference;
import org.springframework.boot.health.contributor.Health;
import org.springframework.boot.health.contributor.HealthIndicator;
import org.springframework.context.annotation.Configuration;

@Configuration
public class L7HealthIndicator implements HealthIndicator {

  private final AtomicReference<Health> healthRef = new AtomicReference<>(Health.up().build());

  @Override
  public Health health() {
    return healthRef.get();
  }

  public void set(final Health health) {
    healthRef.set(health);
  }
}
