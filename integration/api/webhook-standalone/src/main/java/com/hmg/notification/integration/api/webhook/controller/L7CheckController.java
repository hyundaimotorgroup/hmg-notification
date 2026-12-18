package com.hmg.notification.integration.api.webhook.controller;

import com.hmg.notification.integration.api.webhook.config.L7HealthIndicator;
import lombok.NonNull;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/health")
public class L7CheckController {

  private final L7HealthIndicator healthIndicator;

  public L7CheckController(@NonNull final L7HealthIndicator l7HealthIndicator) {
    this.healthIndicator = l7HealthIndicator;
  }
}
