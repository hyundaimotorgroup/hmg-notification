package com.hmg.notification.base.domain.event.config;

import java.util.concurrent.ExecutorService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

@Configuration
public class ThreadPoolConfig {

  private static final int THREAD_POOL_SIZE = 5;

  @Bean(name = "eventSubscriptionThreadPool")
  public ExecutorService eventSubscriptionThreadPool() {
    var executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(THREAD_POOL_SIZE);
    executor.setMaxPoolSize(THREAD_POOL_SIZE);
    executor.setQueueCapacity(1000);
    executor.setTaskDecorator(new ThreadLogDecorator());
    executor.initialize();
    return executor.getThreadPoolExecutor();
  }
}
