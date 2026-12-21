package com.hmg.notification.backends.notifier;

import java.util.Map;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("notifier.parallelism")
public record ParallelismProperties(Pool forkJoin, Map<String, Integer> listenerConcurrency) {

  public record Pool(Integer poolSize) {

  }
}